package com.psychiatric.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Gateway Service - Simple Production-Ready Implementation
 * 
 * Routes requests to microservices with JWT authentication.
 * Configuration loaded from Config Server (gateway-service.yaml).
 */
@SpringBootApplication
public class GatewayServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(GatewayServiceApplication.class, args);
	}

}
