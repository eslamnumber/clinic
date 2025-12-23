package com.psychiatric.gateway.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebMVC Configuration for Gateway
 * 
 * Prevents Spring MVC from treating Gateway routes as static resources.
 * This ensures Gateway RouterFunction handles routing instead of DispatcherServlet.
 */
@Configuration
public class GatewayWebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Disable default static resource handling for Gateway paths
        // This prevents "No static resource" errors
        // Gateway RouterFunction will handle these paths instead
        registry.setOrder(Integer.MAX_VALUE);
    }
}

