# Gateway Service - Complete Implementation Guide

## 📋 Overview

This document describes the complete implementation of the Gateway Service - a simple, production-ready API Gateway built with Spring Cloud Gateway WebMVC.

## 🎯 Purpose

The Gateway Service acts as a single entry point for all microservices, providing:
- **Request Routing** - Routes requests to appropriate microservices
- **JWT Authentication** - Validates JWT tokens for protected endpoints
- **CORS Support** - Handles cross-origin requests
- **Service Discovery** - Uses Eureka for dynamic service discovery
- **Error Handling** - Centralized error handling

## 🏗️ Architecture

### Request Flow

```
Client Request
    ↓
Gateway (Port 8080)
    ↓
JWT Authentication Filter
    ├── Public Endpoint? → Skip authentication
    └── Protected Endpoint? → Validate JWT token
    ↓
Gateway Router (Spring Cloud Gateway WebMVC)
    ├── Match route from gateway-service.yaml
    └── Forward to downstream service via Eureka
    ↓
Downstream Microservice
    ↓
Response back to Client
```

### Service Discovery

Gateway uses **Eureka** for service discovery:
- Services register with Eureka
- Gateway uses `lb://service-name` to load balance requests
- No hardcoded URLs - fully dynamic

## 📁 Project Structure

```
gateway-service/
├── src/main/java/com/psychiatric/gateway/
│   ├── GatewayServiceApplication.java          # Main application entry point
│   ├── config/
│   │   └── GatewaySecurityConfig.java         # Security & CORS configuration
│   ├── filter/
│   │   └── JwtAuthenticationFilter.java      # JWT token validation
│   ├── util/
│   │   └── JwtUtil.java                       # JWT utility methods
│   ├── controller/
│   │   └── HealthController.java              # Health check endpoint
│   └── exception/
│       └── GlobalExceptionHandler.java        # Global error handling
├── src/main/resources/
│   ├── bootstrap.yaml                         # Config Server connection
│   └── application.yaml                       # Local application config
└── pom.xml                                    # Maven dependencies
```

## 🔧 Components

### 1. GatewayServiceApplication

**Location**: `src/main/java/com/psychiatric/gateway/GatewayServiceApplication.java`

**Purpose**: Main Spring Boot application class

**Key Features**:
- Enables Spring Boot auto-configuration
- Gateway WebMVC automatically configured
- Connects to Config Server for configuration

### 2. GatewaySecurityConfig

**Location**: `src/main/java/com/psychiatric/gateway/config/GatewaySecurityConfig.java`

**Purpose**: Security and CORS configuration

**Features**:
- **JWT Filter Integration** - Adds JWT filter to security chain
- **Public Endpoints** - Defines endpoints that don't require authentication
- **CORS Configuration** - Enables cross-origin requests
- **Stateless Sessions** - No session management (JWT-based)

**Public Endpoints**:
- `/auth/**` - All auth service endpoints
- `/api/patients/register` - Patient registration
- `/api/doctors/register` - Doctor registration
- `/health` - Health check
- `/actuator/**` - Actuator endpoints

**Protected Endpoints**:
- All other endpoints require JWT token in `Authorization: Bearer <token>` header

### 3. JwtAuthenticationFilter

**Location**: `src/main/java/com/psychiatric/gateway/filter/JwtAuthenticationFilter.java`

**Purpose**: Validates JWT tokens for protected endpoints

**How It Works**:
1. Checks if endpoint is public → Skip authentication
2. Extracts token from `Authorization` header
3. Validates token using `JwtUtil`
4. If valid → Continue to Gateway routing
5. If invalid → Return 401 Unauthorized

**Public Endpoints** (bypass authentication):
- `/auth/login`
- `/auth/register`
- `/auth/health`
- `/api/patients/register`
- `/api/doctors/register`
- `/actuator`
- `/health`

### 4. JwtUtil

**Location**: `src/main/java/com/psychiatric/gateway/util/JwtUtil.java`

**Purpose**: JWT token utility methods

**Methods**:
- `extractUsername(token)` - Extract username from token
- `extractUserId(token)` - Extract user ID from token
- `extractRole(token)` - Extract user role from token
- `validateToken(token)` - Validate token signature and expiration
- `isTokenExpired(token)` - Check if token is expired

**Configuration**:
- Secret key loaded from `jwt.secret` (must match Auth Service)
- Token expiration from `jwt.expiration`

### 5. HealthController

**Location**: `src/main/java/com/psychiatric/gateway/controller/HealthController.java`

**Purpose**: Health check endpoint

**Endpoint**: `GET /health`

**Response**:
```json
{
  "status": "UP",
  "service": "gateway-service",
  "timestamp": "2025-12-23T22:00:00"
}
```

### 6. GlobalExceptionHandler

**Location**: `src/main/java/com/psychiatric/gateway/exception/GlobalExceptionHandler.java`

**Purpose**: Centralized error handling

**Features**:
- Catches all exceptions
- Returns standardized error response
- Logs errors for debugging

**Error Response Format**:
```json
{
  "timestamp": "2025-12-23T22:00:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Error message",
  "type": "ExceptionType",
  "path": ""
}
```

## ⚙️ Configuration

### Config Server Integration

Gateway loads configuration from **Config Server**:

**bootstrap.yaml**:
```yaml
spring:
  application:
    name: gateway-service
  cloud:
    config:
      uri: http://localhost:8888
      fail-fast: true
      enabled: true
```

### Gateway Routes

Routes are defined in `config-repo/gateway-service.yaml`:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: auth-service
          uri: lb://auth-service
          predicates:
            - Path=/auth/**
        - id: patient-service
          uri: lb://patient-service
          predicates:
            - Path=/api/patients/**
        - id: doctor-service
          uri: lb://doctor-service
          predicates:
            - Path=/api/doctors/**
        - id: appointment-service
          uri: lb://appointment-service
          predicates:
            - Path=/api/appointments/**
        - id: payment-service
          uri: lb://payment-service
          predicates:
            - Path=/api/payments/**
        - id: notification-service
          uri: lb://notification-service
          predicates:
            - Path=/api/notifications/**
```

**Route Configuration Explained**:
- `id` - Unique route identifier
- `uri` - Target service (uses `lb://` for load balancing via Eureka)
- `predicates` - Conditions for matching routes (Path-based)

### JWT Configuration

JWT settings in `config-repo/gateway-service.yaml`:

```yaml
jwt:
  secret: 4312fc9f79be53d62449a33703de3972  # Must match Auth Service
  expiration: 3600000  # 1 hour in milliseconds
```

### Eureka Configuration

```yaml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    register-with-eureka: true
    fetch-registry: true
```

## 🚀 Running the Service

### Prerequisites

1. **Config Server** running on port 8888
2. **Eureka Server** running on port 8761
3. **All microservices** registered with Eureka

### Start Gateway Service

```bash
cd gateway-service
mvn spring-boot:run
```

### Verify Startup

Check logs for:
- Config Server connection
- Eureka registration
- Gateway routes loaded

## 🧪 Testing

### 1. Health Check

```bash
curl http://localhost:8080/health
```

**Expected Response**:
```json
{
  "status": "UP",
  "service": "gateway-service",
  "timestamp": "2025-12-23T22:00:00"
}
```

### 2. Public Endpoint - Patient Registration

```bash
curl -X POST http://localhost:8080/api/patients/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "patient123",
    "email": "patient@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "dateOfBirth": "1990-01-01",
    "phoneNumber": "+1234567890",
    "address": "123 Main St"
  }'
```

**Expected Response**: Patient data + JWT token

### 3. Protected Endpoint - Get Patient (Requires JWT)

```bash
# First, get token from registration or login
TOKEN="your-jwt-token-here"

curl -X GET http://localhost:8080/api/patients/1 \
  -H "Authorization: Bearer $TOKEN"
```

**Expected Response**: Patient data

**Without Token**:
```json
{
  "timestamp": "2025-12-23T22:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Missing or invalid authentication token"
}
```

### 4. Test All Routes

```bash
# Auth Service
curl http://localhost:8080/auth/health

# Patient Service
curl http://localhost:8080/api/patients/1 -H "Authorization: Bearer $TOKEN"

# Doctor Service
curl http://localhost:8080/api/doctors/1 -H "Authorization: Bearer $TOKEN"

# Appointment Service
curl http://localhost:8080/api/appointments -H "Authorization: Bearer $TOKEN"

# Payment Service
curl http://localhost:8080/api/payments -H "Authorization: Bearer $TOKEN"

# Notification Service
curl http://localhost:8080/api/notifications -H "Authorization: Bearer $TOKEN"
```

## 🔍 Troubleshooting

### Issue: 404 Not Found

**Possible Causes**:
1. Route not configured in `gateway-service.yaml`
2. Service not registered in Eureka
3. Service name mismatch (check case sensitivity)

**Solution**:
- Verify route exists in Config Server
- Check Eureka dashboard for registered services
- Ensure service names match exactly

### Issue: 401 Unauthorized

**Possible Causes**:
1. Missing JWT token
2. Invalid/expired token
3. Token secret mismatch

**Solution**:
- Include `Authorization: Bearer <token>` header
- Verify token is not expired
- Ensure JWT secret matches Auth Service

### Issue: 500 Internal Server Error

**Possible Causes**:
1. Downstream service unavailable
2. Configuration error
3. Network issue

**Solution**:
- Check Gateway logs for detailed error
- Verify downstream service is running
- Check network connectivity

### Issue: Routes Not Loading

**Possible Causes**:
1. Config Server not running
2. Config file not found
3. Bootstrap configuration incorrect

**Solution**:
- Verify Config Server is running on port 8888
- Check `config-repo/gateway-service.yaml` exists
- Verify `bootstrap.yaml` configuration

## 📊 Service Ports Reference

| Service | Port |
|---------|------|
| Gateway Service | 8080 |
| Config Server | 8888 |
| Eureka Server | 8761 |
| Auth Service | 8081 |
| Patient Service | 8082 |
| Doctor Service | 8083 |
| Appointment Service | 8084 |
| Payment Service | 8085 |
| Notification Service | 8086 |

## 🔐 Security Features

### JWT Authentication
- Token validation on every protected request
- Token expiration checking
- Signature verification

### CORS Support
- Configured for cross-origin requests
- **Production Note**: Update `allowedOrigins` to specific domains

### Public vs Protected Endpoints
- Clear separation of public and protected endpoints
- Easy to add new public endpoints

## 🎯 Production Readiness

### ✅ Implemented
- JWT authentication
- Error handling
- Health checks
- CORS support
- Service discovery
- Centralized configuration

### ⚠️ Production Considerations

1. **CORS Configuration**
   - Update `allowedOrigins` from `*` to specific domains
   - Configure `allowCredentials` if needed

2. **JWT Secret**
   - Use strong, randomly generated secret
   - Store in secure configuration (not in code)

3. **Logging**
   - Configure appropriate log levels
   - Set up log aggregation

4. **Monitoring**
   - Enable Actuator endpoints
   - Set up health checks
   - Monitor Gateway metrics

5. **Rate Limiting**
   - Consider adding rate limiting
   - Protect against DDoS attacks

6. **SSL/TLS**
   - Enable HTTPS in production
   - Configure SSL certificates

## 📝 Summary

This Gateway Service provides:

✅ **Simple Architecture** - Clean, maintainable code structure
✅ **JWT Authentication** - Secure token-based authentication
✅ **Dynamic Routing** - Automatic routing via Eureka service discovery
✅ **Error Handling** - Centralized error handling
✅ **Production Ready** - Ready for deployment with minor configuration updates

The implementation is **simple, clean, and production-ready** - no complex configurations, just straightforward Spring Cloud Gateway WebMVC with JWT authentication.

