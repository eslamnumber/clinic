package com.psychiatric.appointment.config;

import com.psychiatric.appointment.exception.FeignException;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class FeignErrorDecoder implements ErrorDecoder {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Exception decode(String methodKey, Response response) {
        String serviceName = extractServiceName(methodKey);
        String errorMessage = extractErrorMessage(response);
        
        log.error("Feign client error - Service: {}, Status: {}, Message: {}", 
                serviceName, response.status(), errorMessage);

        // Return custom exception with proper status code
        return new FeignException(serviceName, response.status(), errorMessage);
    }

    private String extractServiceName(String methodKey) {
        // Extract service name from method key (e.g., "PatientServiceClient#getPatientById")
        if (methodKey.contains("#")) {
            return methodKey.split("#")[0].replace("Client", " Service");
        }
        return "Unknown Service";
    }

    private String extractErrorMessage(Response response) {
        try {
            if (response.body() != null) {
                InputStream bodyStream = response.body().asInputStream();
                @SuppressWarnings("unchecked")
                Map<String, Object> errorBody = objectMapper.readValue(bodyStream, HashMap.class);
                
                // Try to extract message from error response
                if (errorBody.containsKey("message")) {
                    return (String) errorBody.get("message");
                }
                if (errorBody.containsKey("error")) {
                    return (String) errorBody.get("error");
                }
            }
        } catch (IOException e) {
            log.warn("Failed to parse error response body: {}", e.getMessage());
        }
        
        // Fallback to status-based message
        return switch (response.status()) {
            case 400 -> "Bad Request - Invalid data provided";
            case 404 -> "Resource not found";
            case 500 -> "Internal Server Error";
            default -> "Error occurred: " + (response.reason() != null ? response.reason() : "Unknown error");
        };
    }
}

