package com.psychiatric.gateway.filter;

import com.psychiatric.gateway.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    // Public endpoints that don't require authentication
    private static final List<String> PUBLIC_ENDPOINTS = Arrays.asList(
            "/auth/login",
            "/auth/register",
            "/auth/health",
            "/api/patients/register",
            "/api/doctors/register",
            "/actuator",
            "/health"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestPath = request.getRequestURI();
        String method = request.getMethod();

        log.debug("Processing request: {} {}", method, requestPath);

        // Skip authentication for public endpoints
        if (isPublicEndpoint(requestPath)) {
            log.debug("Public endpoint, skipping authentication: {}", requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        // Extract token from Authorization header
        String token = extractTokenFromRequest(request);

        if (token == null) {
            log.warn("No JWT token found in request: {} {}", method, requestPath);
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Missing or invalid authentication token");
            return;
        }

        // Validate token
        if (!jwtUtil.validateToken(token)) {
            log.warn("Invalid JWT token for request: {} {}", method, requestPath);
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Invalid or expired authentication token");
            return;
        }

        try {
            // Extract user information from token
            Long userId = jwtUtil.extractUserId(token);
            String username = jwtUtil.extractUsername(token);
            String role = jwtUtil.extractRole(token);

            log.debug("Authenticated user: userId={}, username={}, role={}", userId, username, role);

            // Token is valid, continue with the filter chain
            // Gateway will handle routing and can access token from Authorization header
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            log.error("Error processing JWT token: {}", e.getMessage(), e);
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Error processing authentication token");
        }
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private boolean isPublicEndpoint(String path) {
        return PUBLIC_ENDPOINTS.stream().anyMatch(path::startsWith);
    }

    private void sendErrorResponse(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\"}",
                java.time.LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                ""
        ));
    }
}

