# How to Use the Psychiatric Clinic Management System

A comprehensive guide to setting up and using the Psychiatric Clinic Management System.

## 📋 Table of Contents

- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Setup Instructions](#setup-instructions)
- [Running the Application](#running-the-application)
- [Using the Application](#using-the-application)
  - [For Patients](#for-patients)
  - [For Doctors](#for-doctors)
- [Common Workflows](#common-workflows)
- [Testing the Application](#testing-the-application)
- [Troubleshooting](#troubleshooting)

---

## 🔧 Prerequisites

Before you begin, ensure you have the following installed:

- **Java 21** or higher
  - Check: `java -version`
  - Download: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://openjdk.org/)
  
- **Maven 3.6+**
  - Check: `mvn -version`
  - Download: [Apache Maven](https://maven.apache.org/download.cgi)
  
- **Docker and Docker Compose**
  - Download: [Docker Desktop](https://www.docker.com/products/docker-desktop/)
  - Includes Docker Compose
  
- **Postman** (for API testing)
  - Download: [Postman](https://www.postman.com/downloads/)

---

## 🚀 Quick Start

### 1. Clone the Repository

```bash
git clone https://github.com/eslamnumber/clinic
cd clinic
```

### 2. Start Infrastructure with Docker Compose

Start the required infrastructure (PostgreSQL databases) using Docker Compose:

```bash
docker-compose up -d
```

This command will:
- Start PostgreSQL container
- Automatically create all required databases:
  - `auth_db`
  - `patient_db`
  - `doctor_db`
  - `appointment_db`
  - `payment_db`
  - `notification_db`

**No manual database setup required!** Docker Compose handles everything automatically.

**Verify Docker containers are running**:
```bash
docker-compose ps
```

### 3. Start Services

Start services in the following order:

```bash
# Terminal 1: Config Server
cd config-server
mvn spring-boot:run

# Terminal 2: Discovery Service (Eureka)
cd discovery-service
mvn spring-boot:run

# Terminal 3: Auth Service
cd Auth-service
mvn spring-boot:run

# Terminal 4: Patient Service
cd Patient-Service
mvn spring-boot:run

# Terminal 5: Doctor Service
cd doctor-service
mvn spring-boot:run

# Terminal 6: Appointment Service
cd appointment-service
mvn spring-boot:run

# Terminal 7: Payment Service
cd payment-service
mvn spring-boot:run

# Terminal 8: Notification Service
cd notification-service
mvn spring-boot:run

# Terminal 9: Gateway Service
cd gateway-service
mvn spring-boot:run
```

### 5. Verify Services

- **Eureka Dashboard**: http://localhost:8761
- **Gateway Health**: http://localhost:8080/health
- **Config Server**: http://localhost:8888

---

## 📖 Setup Instructions

### Step 1: Infrastructure Setup

1. **Install Docker and Docker Compose** (if not already installed)
2. **Start infrastructure** using Docker Compose:
   ```bash
   docker-compose up -d
   ```
3. **Verify containers are running**:
   ```bash
   docker-compose ps
   ```
   
**That's it!** All databases are created automatically - no manual setup needed.

### Step 2: Configuration

1. **Verify JWT secret** matches in:
   - `config-repo/auth-service.yaml`
   - `config-repo/gateway-service.yaml`

**Note**: Database credentials are typically configured in the docker-compose.yml file. If you need to change them, update both docker-compose.yml and the service configuration files.

### Step 3: Build Projects

```bash
# Build all services
mvn clean install

# Or build individual service
cd <service-directory>
mvn clean install
```

### Step 4: Start Services

**Important**: Start services in this exact order:

1. **Config Server** (Port 8888)
2. **Discovery Service** (Port 8761)
3. **Auth Service** (Port 8081)
4. **Patient Service** (Port 8082)
5. **Doctor Service** (Port 8083)
6. **Appointment Service** (Port 8084)
7. **Payment Service** (Port 8085)
8. **Notification Service** (Port 8086)
9. **Gateway Service** (Port 8080)

**Using Maven**:
```bash
cd <service-directory>
mvn spring-boot:run
```

**Using JAR**:
```bash
cd <service-directory>
mvn clean package
java -jar target/<service-name>-0.0.1-SNAPSHOT.jar
```

---

## 💻 Using the Application

### Base URL

All API requests should be sent to:
```
http://localhost:8080
```

This is the Gateway Service that routes requests to appropriate microservices.

---

## 👤 For Patients

### 1. Register as a Patient

**Endpoint**: `POST /api/patients/register`

**Request**:
```bash
curl -X POST http://localhost:8080/api/patients/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "SecurePass123!",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+1234567890",
    "dateOfBirth": "1990-01-15",
    "address": "123 Main Street, City, State",
    "medicalHistory": "Previous psychiatric consultation in 2020",
    "emergencyContact": "Jane Doe",
    "emergencyPhone": "+1234567891"
  }'
```

**Response**:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "PATIENT",
  "patientId": 1,
  "firstName": "John",
  "lastName": "Doe",
  ...
}
```

**Save the `accessToken`** - you'll need it for authenticated requests!

---

### 2. View Your Profile

**Endpoint**: `GET /api/patients/me`

**Request**:
```bash
curl -X GET http://localhost:8080/api/patients/me \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 1"
```

---

### 3. Update Your Profile

**Endpoint**: `PUT /api/patients/me`

**Request**:
```bash
curl -X PUT http://localhost:8080/api/patients/me \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 1" \
  -H "Content-Type: application/json" \
  -d '{
    "phone": "+1234567890",
    "address": "456 New Street, City, State",
    "medicalHistory": "Updated medical history"
  }'
```

---

### 4. View Available Doctors

**Endpoint**: `GET /api/doctors`

**Request**:
```bash
curl -X GET http://localhost:8080/api/doctors \
  -H "Authorization: Bearer <your-token>"
```

---

### 5. View Doctor Availability

**Endpoint**: `GET /api/doctors/{doctorId}/availability/available`

**Request**:
```bash
curl -X GET "http://localhost:8080/api/doctors/1/availability/available?startDate=2024-12-25T00:00:00&endDate=2025-01-25T00:00:00" \
  -H "Authorization: Bearer <your-token>"
```

---

### 6. Book an Appointment

**Endpoint**: `POST /api/appointments`

**Request**:
```bash
curl -X POST http://localhost:8080/api/appointments \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 1" \
  -H "Content-Type: application/json" \
  -d '{
    "doctorId": 1,
    "availabilityId": 5,
    "notes": "First consultation for anxiety"
  }'
```

**Response**:
```json
{
  "id": 1,
  "patientId": 1,
  "doctorId": 1,
  "availabilityId": 5,
  "appointmentDateTime": "2024-12-25T10:00:00",
  "status": "PENDING",
  "fee": 150.00,
  "notes": "First consultation for anxiety",
  ...
}
```

**Note**: You'll receive an email notification confirming your appointment!

---

### 7. View Your Appointments

**Endpoint**: `GET /api/appointments/mine`

**Request**:
```bash
curl -X GET http://localhost:8080/api/appointments/mine \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 1"
```

---

### 8. Cancel an Appointment

**Endpoint**: `PUT /api/appointments/{id}/cancel`

**Request**:
```bash
curl -X PUT http://localhost:8080/api/appointments/1/cancel \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 1" \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Schedule conflict"
  }'
```

**Note**: Cancelling within 24 hours of the appointment may incur a penalty.

---

### 9. Make a Payment

**Endpoint**: `POST /api/payments`

**Request**:
```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 1" \
  -H "Content-Type: application/json" \
  -d '{
    "appointmentId": 1,
    "amount": 150.00,
    "paymentType": "APPOINTMENT_FEE",
    "paymentMethod": "CREDIT_CARD"
  }'
```

---

### 10. View Your Payments

**Endpoint**: `GET /api/payments/mine`

**Request**:
```bash
curl -X GET http://localhost:8080/api/payments/mine \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 1"
```

---

## 👨‍⚕️ For Doctors

### 1. Register as a Doctor

**Endpoint**: `POST /api/doctors/register`

**Request**:
```bash
curl -X POST http://localhost:8080/api/doctors/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "dr_smith",
    "email": "dr.smith@example.com",
    "password": "SecurePass123!",
    "firstName": "Jane",
    "lastName": "Smith",
    "specialization": "Psychiatry",
    "licenseNumber": "LIC123456",
    "phone": "+1234567890",
    "consultationFee": 150.00,
    "bio": "Experienced psychiatrist with 10 years of practice",
    "yearsOfExperience": 10
  }'
```

**Response**: Returns JWT token and doctor details

---

### 2. View Your Profile

**Endpoint**: `GET /api/doctors/me`

**Request**:
```bash
curl -X GET http://localhost:8080/api/doctors/me \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 2"
```

---

### 3. Update Your Profile

**Endpoint**: `PUT /api/doctors/me`

**Request**:
```bash
curl -X PUT http://localhost:8080/api/doctors/me \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 2" \
  -H "Content-Type: application/json" \
  -d '{
    "specialization": "Clinical Psychiatry",
    "consultationFee": 175.00,
    "bio": "Updated bio"
  }'
```

---

### 4. Set Your Availability

**Endpoint**: `POST /api/doctors/{doctorId}/availability`

**Request**:
```bash
curl -X POST http://localhost:8080/api/doctors/1/availability \
  -H "Authorization: Bearer <your-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "startTime": "2024-12-25T09:00:00",
    "endTime": "2024-12-25T17:00:00",
    "isAvailable": true
  }'
```

---

### 5. View Your Appointments

**Endpoint**: `GET /api/appointments/doctor/me`

**Request**:
```bash
curl -X GET http://localhost:8080/api/appointments/doctor/me \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 2"
```

---

### 6. Confirm an Appointment

**Endpoint**: `PUT /api/appointments/{id}/confirm`

**Request**:
```bash
curl -X PUT http://localhost:8080/api/appointments/1/confirm \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 2"
```

---

### 7. Complete an Appointment

**Endpoint**: `PUT /api/appointments/{id}/complete`

**Request**:
```bash
curl -X PUT http://localhost:8080/api/appointments/1/complete \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 2"
```

---

### 8. Mark Appointment as No Show

**Endpoint**: `PUT /api/appointments/{id}/noshow`

**Request**:
```bash
curl -X PUT http://localhost:8080/api/appointments/1/noshow \
  -H "Authorization: Bearer <your-token>" \
  -H "X-User-Id: 2"
```

---

## 🔄 Common Workflows

### Workflow 1: Patient Registration and Appointment Booking

1. **Register Patient**
   ```bash
   POST /api/patients/register
   ```
   - Saves JWT token from response

2. **View Available Doctors**
   ```bash
   GET /api/doctors
   ```

3. **Check Doctor Availability**
   ```bash
   GET /api/doctors/{doctorId}/availability/available
   ```

4. **Book Appointment**
   ```bash
   POST /api/appointments
   ```
   - Receives email notification

5. **Create Payment**
   ```bash
   POST /api/payments
   ```

6. **Process Payment**
   ```bash
   POST /api/payments/{id}/process
   ```

---

### Workflow 2: Doctor Setup and Appointment Management

1. **Register Doctor**
   ```bash
   POST /api/doctors/register
   ```

2. **Set Availability**
   ```bash
   POST /api/doctors/{doctorId}/availability
   ```

3. **View Appointments**
   ```bash
   GET /api/appointments/doctor/me
   ```

4. **Confirm Appointment**
   ```bash
   PUT /api/appointments/{id}/confirm
   ```

5. **Complete Appointment**
   ```bash
   PUT /api/appointments/{id}/complete
   ```

---

### Workflow 3: Appointment Cancellation

1. **View My Appointments**
   ```bash
   GET /api/appointments/mine
   ```

2. **Cancel Appointment**
   ```bash
   PUT /api/appointments/{id}/cancel
   ```
   - May incur penalty if cancelled within 24 hours

3. **View Penalties** (if applicable)
   ```bash
   GET /api/penalties/mine
   ```

4. **Pay Penalty** (if applicable)
   ```bash
   POST /api/penalties/{id}/pay
   ```

---

## 🧪 Testing the Application

### Using Postman

1. **Import Collections**
   - Import the provided Postman collections:
     - `Auth-Service-Postman-Collection.json`
     - `Patient-Service-Postman-Collection.json`
     - `Doctor-Service-Postman-Collection.json`
     - `Appointment-Service-Postman-Collection.json`
     - `Payment-Service-Postman-Collection.json`
     - `Complete-Gateway-Testing-Collection.json`

2. **Set Environment Variables**
   - Create a Postman environment
   - Set variables:
     - `baseUrl`: `http://localhost:8080`
     - `token`: (will be set automatically after login/registration)

3. **Run Collections**
   - Collections include automated workflows
   - Variables are set automatically between requests

---

### Using cURL

All examples above use cURL. Make sure to:
- Replace `<your-token>` with actual JWT token
- Replace `{id}` with actual IDs
- Update dates and other values as needed

---

### Health Checks

Test if services are running:

```bash
# Gateway
curl http://localhost:8080/health

# Auth Service
curl http://localhost:8080/auth/health

# Patient Service
curl http://localhost:8080/api/patients/health

# Doctor Service
curl http://localhost:8080/api/doctors/health

# Appointment Service
curl http://localhost:8080/api/appointments/health

# Payment Service
curl http://localhost:8080/api/payments/health

# Notification Service
curl http://localhost:8080/api/notifications/health
```

---

## 🔧 Troubleshooting

### Issue: Services Won't Start

**Problem**: Service fails to start

**Solutions**:
1. Check if Docker containers are running: `docker-compose ps`
2. Verify Docker Compose is up: `docker-compose up -d`
3. Ensure Config Server is running first
4. Check if ports are already in use
5. Review service logs for errors
6. Check Docker logs: `docker-compose logs`

---

### Issue: 401 Unauthorized

**Problem**: Getting 401 errors on protected endpoints

**Solutions**:
1. Check if JWT token is included in `Authorization` header
2. Verify token format: `Bearer <token>`
3. Check if token has expired (tokens expire after 1 hour)
4. Login again to get a new token

---

### Issue: 404 Not Found

**Problem**: Getting 404 errors

**Solutions**:
1. Verify service is running
2. Check Eureka dashboard: http://localhost:8761
3. Ensure service is registered with Eureka
4. Verify endpoint URL is correct
5. Check Gateway routes configuration

---

### Issue: Database Connection Error

**Problem**: Cannot connect to database

**Solutions**:
1. Verify Docker containers are running: `docker-compose ps`
2. Check if PostgreSQL container is up: `docker-compose logs postgres`
3. Restart Docker Compose: `docker-compose restart`
4. Verify database credentials match docker-compose.yml
5. Check if port 5432 is available

---

### Issue: Service Discovery Not Working

**Problem**: Services can't find each other

**Solutions**:
1. Ensure Discovery Service (Eureka) is running first
2. Check Eureka dashboard: http://localhost:8761
3. Verify services are registered
4. Check service names match exactly (case-sensitive)
5. Ensure Config Server is running

---

### Issue: JWT Token Invalid

**Problem**: Token validation fails

**Solutions**:
1. Verify JWT secret matches in:
   - `config-repo/auth-service.yaml`
   - `config-repo/gateway-service.yaml`
2. Check token expiration
3. Get a new token by logging in again
4. Verify token is not corrupted

---

## 📝 Important Notes

1. **Docker Compose First**: Always start Docker Compose before starting services:
   ```bash
   docker-compose up -d
   ```
   This creates all databases automatically - no manual setup needed!

2. **Service Startup Order**: Always start services in the correct order:
   - Config Server → Discovery Service → Other Services → Gateway

3. **JWT Tokens**: 
   - Tokens expire after 1 hour
   - Store tokens securely
   - Include in `Authorization: Bearer <token>` header

4. **X-User-Id Header**: 
   - Required for user-specific endpoints
   - Gateway extracts from JWT token, but you can also provide it explicitly

5. **Database**: 
   - Each service has its own database
   - Databases are created automatically by Docker Compose
   - Tables are created automatically on first run
   - Use `ddl-auto: update` in development
   - **No manual database creation needed!**

6. **Notifications**: 
   - Email notifications are sent asynchronously
   - Check notification status via `/api/notifications/recipient/{id}`

---

## 🎯 Quick Reference

### Base URL
```
http://localhost:8080
```

### Authentication Header
```
Authorization: Bearer <jwt-token>
```

### User ID Header
```
X-User-Id: <user-id>
```

### Service Ports
- Gateway: 8080
- Auth: 8081
- Patient: 8082
- Doctor: 8083
- Appointment: 8084
- Payment: 8085
- Notification: 8086
- Config Server: 8888
- Eureka: 8761

---

## 📚 Additional Resources

- [Main README](./README.md) - Complete project documentation
- [API Documentation](./API_DOCUMENTATION.md) - Detailed API reference
- [Gateway Implementation Guide](./gateway-service/GATEWAY_IMPLEMENTATION_README.md) - Gateway details

---

## 💡 Tips

1. **Use Postman Collections**: Import the provided collections for easy testing
2. **Check Eureka Dashboard**: Monitor service registration
3. **Review Logs**: Check service logs for detailed error messages
4. **Test Health Endpoints**: Verify services are running before testing
5. **Save Tokens**: Store JWT tokens securely for reuse

---

**Last Updated**: December 2024

**Need Help?** Check the troubleshooting section or review the main README for detailed information.

