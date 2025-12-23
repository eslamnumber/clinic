package com.psychiatric.gateway.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.Enumeration;
import java.util.List;

/**
 * Gateway Routing Filter
 * 
 * Intercepts Gateway routes before DispatcherServlet can handle them.
 * Forwards requests to appropriate microservices via Eureka service discovery.
 * 
 * This filter runs before DispatcherServlet to ensure Gateway routing happens first.
 */
@Component
@Order(1) // Run before other filters
@Slf4j
public class GatewayRoutingFilter extends OncePerRequestFilter {

    private final DiscoveryClient discoveryClient;
    private final RestClient restClient;

    public GatewayRoutingFilter(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
        this.restClient = RestClient.builder().build();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        log.debug("GatewayRoutingFilter: {} {}", method, path);

        // Skip if this is a local endpoint (health, actuator)
        if (path.equals("/health") || path.startsWith("/actuator/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Check if this is a Gateway route
        String serviceName = getServiceNameForPath(path);
        
        if (serviceName != null) {
            // This is a Gateway route - forward to service
            try {
                forwardToService(request, response, serviceName, path);
                return; // Don't continue filter chain
            } catch (Exception e) {
                log.error("Error forwarding to service {}: {}", serviceName, e.getMessage(), e);
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Gateway routing error: " + e.getMessage());
                return;
            }
        }

        // Not a Gateway route - continue to DispatcherServlet
        filterChain.doFilter(request, response);
    }

    private String getServiceNameForPath(String path) {
        // Handle exact matches and paths with trailing slashes
        if (path.equals("/auth") || path.startsWith("/auth/")) {
            return "auth-service";
        } else if (path.equals("/api/patients") || path.startsWith("/api/patients/")) {
            return "patient-service";
        } else if (path.equals("/api/doctors") || path.startsWith("/api/doctors/")) {
            return "doctor-service";
        } else if (path.equals("/api/appointments") || path.startsWith("/api/appointments/")) {
            return "appointment-service";
        } else if (path.equals("/api/payments") || path.startsWith("/api/payments/")) {
            return "payment-service";
        } else if (path.equals("/api/notifications") || path.startsWith("/api/notifications/")) {
            return "notification-service";
        }
        return null;
    }

    private void forwardToService(HttpServletRequest request, HttpServletResponse response, 
                                   String serviceName, String path) throws Exception {
        
        // Get service instances from Eureka
        List<org.springframework.cloud.client.ServiceInstance> instances = 
            discoveryClient.getInstances(serviceName);
        
        if (instances.isEmpty()) {
            log.error("No instances found for service: {}", serviceName);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, 
                "Service " + serviceName + " is not available");
            return;
        }

        // Use first available instance (simple load balancing)
        org.springframework.cloud.client.ServiceInstance instance = instances.get(0);
        URI serviceUri = instance.getUri();
        
        // Build target URL
        UriComponentsBuilder uriBuilder = UriComponentsBuilder
            .fromUri(serviceUri)
            .path(path);
        
        if (request.getQueryString() != null) {
            uriBuilder.query(request.getQueryString());
        }
        
        URI targetUri = uriBuilder.build().toUri();
        
        log.info("Forwarding {} {} to {}", request.getMethod(), path, targetUri);
        
        // Make HTTP request to service using RestClient
        RestClient.RequestBodySpec requestSpec = restClient
            .method(HttpMethod.valueOf(request.getMethod()))
            .uri(targetUri);
        
        // Copy headers (preserve Content-Type and other important headers)
        Enumeration<String> headerNames = request.getHeaderNames();
        boolean hasContentType = false;
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String lowerHeaderName = headerName.toLowerCase();
            // Skip headers that shouldn't be forwarded
            if (!lowerHeaderName.equals("host") && 
                !lowerHeaderName.equals("content-length") &&
                !lowerHeaderName.equals("connection") &&
                !lowerHeaderName.equals("transfer-encoding")) {
                String headerValue = request.getHeader(headerName);
                requestSpec.header(headerName, headerValue);
                if (lowerHeaderName.equals("content-type")) {
                    hasContentType = true;
                }
            }
        }
        
        // Ensure Content-Type is set for POST/PUT/PATCH requests with body
        if (!hasContentType && request.getContentLengthLong() > 0 && 
            (request.getMethod().equals("POST") || request.getMethod().equals("PUT") || request.getMethod().equals("PATCH"))) {
            requestSpec.header("Content-Type", "application/json");
        }
        
        // Execute request
        ResponseEntity<byte[]> serviceResponse;
        String httpMethod = request.getMethod();
        long contentLength = request.getContentLengthLong();
        
        try {
            if (contentLength > 0 && 
                (httpMethod.equals("POST") || httpMethod.equals("PUT") || httpMethod.equals("PATCH"))) {
                // Read request body
                byte[] body = request.getInputStream().readAllBytes();
                log.info("Forwarding {} request with body ({} bytes) to {}", httpMethod, body.length, targetUri);
                
                // Log body content for debugging (first 500 chars)
                if (log.isDebugEnabled() && body.length > 0) {
                    String bodyPreview = new String(body, 0, Math.min(500, body.length));
                    log.debug("Request body preview: {}", bodyPreview);
                }
                
                // Ensure Content-Type is set before sending body
                if (!hasContentType) {
                    requestSpec.header("Content-Type", "application/json");
                }
                
                serviceResponse = requestSpec.body(body).retrieve().toEntity(byte[].class);
            } else {
                log.debug("Forwarding {} request (no body) to {}", httpMethod, targetUri);
                serviceResponse = requestSpec.retrieve().toEntity(byte[].class);
            }
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            // Forward 4xx errors from the service
            log.warn("Service returned client error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            response.setStatus(e.getStatusCode().value());
            response.setContentType("application/json");
            if (e.getResponseBodyAsString() != null) {
                response.getWriter().write(e.getResponseBodyAsString());
            }
            return;
        } catch (org.springframework.web.client.HttpServerErrorException e) {
            // Forward 5xx errors from the service
            log.error("Service returned server error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            response.setStatus(e.getStatusCode().value());
            response.setContentType("application/json");
            if (e.getResponseBodyAsString() != null) {
                response.getWriter().write(e.getResponseBodyAsString());
            }
            return;
        }
        
        // Copy response status
        response.setStatus(serviceResponse.getStatusCode().value());
        
        // Set Content-Type first
        if (serviceResponse.getHeaders().getContentType() != null) {
            response.setContentType(serviceResponse.getHeaders().getContentType().toString());
        } else {
            response.setContentType("application/json");
        }
        
        // Copy response headers (exclude problematic headers)
        serviceResponse.getHeaders().forEach((name, values) -> {
            String lowerName = name.toLowerCase();
            // Skip headers that shouldn't be forwarded or will be set automatically
            if (!lowerName.equals("content-length") && 
                !lowerName.equals("transfer-encoding") &&
                !lowerName.equals("connection") &&
                !lowerName.equals("keep-alive") &&
                !lowerName.equals("content-type")) { // Content-Type already set above
                // Use setHeader for single values to avoid duplicates
                if (values.size() == 1) {
                    response.setHeader(name, values.get(0));
                } else if (values.size() > 1) {
                    // Multiple values - set first, then add rest
                    response.setHeader(name, values.get(0));
                    for (int i = 1; i < values.size(); i++) {
                        response.addHeader(name, values.get(i));
                    }
                }
            }
        });
        
        // Write response body with explicit Content-Length to avoid chunked encoding
        if (serviceResponse.getBody() != null && serviceResponse.getBody().length > 0) {
            // Set Content-Length BEFORE writing to prevent chunked encoding
            response.setContentLength(serviceResponse.getBody().length);
            response.getOutputStream().write(serviceResponse.getBody());
            response.getOutputStream().flush();
        } else {
            // No body - set Content-Length to 0
            response.setContentLength(0);
        }
    }
}


