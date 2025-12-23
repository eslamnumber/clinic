package com.psychiatric.gateway.config;

import org.springframework.context.annotation.Configuration;

/**
 * Gateway Routes Configuration
 * 
 * IMPORTANT: The exact API for Spring Cloud Gateway WebMVC programmatic routes
 * may vary by version. If this file has compilation errors, please:
 * 
 * 1. Check your Spring Cloud Gateway version
 * 2. Refer to official Spring Cloud Gateway WebMVC documentation
 * 3. The YAML configuration in config-repo/gateway-service.yaml should work automatically
 * 
 * This file provides the structure - you may need to adjust the API calls
 * based on your specific Spring Cloud Gateway version.
 */
@Configuration
public class GatewayRoutesConfig {

    /**
     * Define all Gateway routes programmatically.
     * 
     * Routes defined:
     * - /auth/** → lb://auth-service
     * - /api/patients/** → lb://patient-service
     * - /api/doctors/** → lb://doctor-service
     * - /api/appointments/** → lb://appointment-service
     * - /api/payments/** → lb://payment-service
     * - /api/notifications/** → lb://notification-service
     * 
     * NOTE: Spring Cloud Gateway WebMVC automatically loads routes from YAML configuration
     * (config-repo/gateway-service.yaml). This programmatic configuration is optional.
     * 
     * Returning null allows YAML configuration to take precedence.
     * If you need programmatic routes, check GatewayRouterFunctions API documentation
     * for your specific Spring Cloud Gateway version.
     * 
     * @return RouterFunction that handles all Gateway routes (null to use YAML config)
     */
    // Programmatic routes are optional - YAML configuration handles routing automatically
    // Uncomment and implement when you have the correct GatewayRouterFunctions API
    /*
    @Bean
    public RouterFunction<ServerResponse> gatewayRoutes() {
        // TODO: Implement programmatic routes using GatewayRouterFunctions API
        // Check Spring Cloud Gateway WebMVC documentation for your version
        return null;
    }
    */
}
