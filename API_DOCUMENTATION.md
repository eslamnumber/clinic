# API Documentation - Gateway Endpoints

Complete API documentation for all endpoints accessible through the Gateway Service.

**Base URL**: `http://localhost:8080`

All requests go through the Gateway Service, which handles authentication, routing, and request forwarding to appropriate microservices.

---

## 📋 Table of Contents

- [Authentication](#authentication)
- [Public Endpoints](#public-endpoints)
- [Protected Endpoints](#protected-endpoints)
  - [Auth Service APIs](#auth-service-apis)
  - [Patient Service APIs](#patient-service-apis)
  - [Doctor Service APIs](#doctor-service-apis)
  - [Appointment Service APIs](#appointment-service-apis)
  - [Payment Service APIs](#payment-service-apis)
  - [Penalty Service APIs](#penalty-service-apis)
  - [Notification Service APIs](#notification-service-apis)
- [Common Headers](#common-headers)
- [Error Responses](#error-responses)
- [Status Codes](#status-codes)

---

## 🔐 Authentication

Most endpoints require JWT authentication. Include the token in the `Authorization` header:

```
Authorization: Bearer <your-jwt-token>
```

**Token Expiration**: 1 hour (3600 seconds)

**How to get a token**:
1. Register as Patient/Doctor (returns token)
2. Login via `/auth/login` (returns token)

---

## 🌐 Public Endpoints

These endpoints **do not require authentication**:

- `POST /auth/register` - Register user
- `POST /auth/login` - User login
- `GET /auth/health` - Auth service health check
- `POST /api/patients/register` - Register patient (includes user registration)
- `POST /api/doctors/register` - Register doctor (includes user registration)
- `GET /health` - Gateway health check
- `GET /actuator/**` - Actuator endpoints

---

## 🔒 Protected Endpoints

All other endpoints require a valid JWT token in the `Authorization` header.

---

## 🔑 Auth Service APIs

### Register User

**Endpoint**: `POST /auth/register`

**Authentication**: ❌ Public

**Request Body**:
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "role": "PATIENT"
}
```

**Validation**:
- Username: 3-100 characters
- Email: Valid email format
- Password: Minimum 8 characters, must contain uppercase, lowercase, number, and special character
- Role: `PATIENT`, `DOCTOR`, or `ADMIN`

**Response** (201 Created):
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "PATIENT",
  "createdAt": "2024-12-23T10:00:00"
}
```

---

### Login

**Endpoint**: `POST /auth/login`

**Authentication**: ❌ Public

**Request Body**:
```json
{
  "username": "john_doe",
  "password": "SecurePass123!"
}
```

**Response** (200 OK):
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "PATIENT",
  "createdAt": "2024-12-23T10:00:00"
}
```

---

### Get User by ID

**Endpoint**: `GET /auth/users/{userId}`

**Authentication**: ✅ Required

**Path Parameters**:
- `userId` (Long) - User ID

**Response** (200 OK):
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "PATIENT",
  "enabled": true,
  "createdAt": "2024-12-23T10:00:00"
}
```

---

### Check User Exists

**Endpoint**: `GET /auth/users/{userId}/exists`

**Authentication**: ✅ Required

**Path Parameters**:
- `userId` (Long) - User ID

**Response** (200 OK):
```json
true
```

---

### Health Check

**Endpoint**: `GET /auth/health`

**Authentication**: ❌ Public

**Response** (200 OK):
```
Auth Service is running
```

---

## 👤 Patient Service APIs

### Register Patient

**Endpoint**: `POST /api/patients/register`

**Authentication**: ❌ Public

**Description**: Registers both user account (in Auth Service) and patient profile (in Patient Service) in a single request.

**Request Body**:
```json
{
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
}
```

**Validation**:
- Username: 3-100 characters
- Email: Valid email format
- Password: Minimum 6 characters
- First name: Required
- Last name: Required

**Response** (201 Created):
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
  "phone": "+1234567890",
  "dateOfBirth": "1990-01-15",
  "address": "123 Main Street, City, State",
  "medicalHistory": "Previous psychiatric consultation in 2020",
  "emergencyContact": "Jane Doe",
  "emergencyPhone": "+1234567891",
  "createdAt": "2024-12-23T10:00:00"
}
```

---

### Get Patient by ID

**Endpoint**: `GET /api/patients/{id}`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Patient ID

**Response** (200 OK):
```json
{
  "id": 1,
  "userId": 1,
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "dateOfBirth": "1990-01-15",
  "address": "123 Main Street, City, State",
  "medicalHistory": "Previous psychiatric consultation in 2020",
  "emergencyContact": "Jane Doe",
  "emergencyPhone": "+1234567891",
  "createdAt": "2024-12-23T10:00:00",
  "updatedAt": "2024-12-23T10:00:00"
}
```

---

### Get Patient by User ID

**Endpoint**: `GET /api/patients/user/{userId}`

**Authentication**: ✅ Required

**Path Parameters**:
- `userId` (Long) - User ID

**Response**: Same as Get Patient by ID

---

### Get My Profile

**Endpoint**: `GET /api/patients/me`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - User ID (extracted from JWT token by Gateway)

**Response**: Same as Get Patient by ID

---

### Get All Patients

**Endpoint**: `GET /api/patients`

**Authentication**: ✅ Required

**Response** (200 OK):
```json
[
  {
    "id": 1,
    "userId": 1,
    "firstName": "John",
    "lastName": "Doe",
    ...
  },
  {
    "id": 2,
    "userId": 2,
    "firstName": "Jane",
    "lastName": "Smith",
    ...
  }
]
```

---

### Update Patient

**Endpoint**: `PUT /api/patients/{id}`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Patient ID

**Request Body**:
```json
{
  "phone": "+1234567890",
  "dateOfBirth": "1990-01-15",
  "address": "456 New Street, City, State",
  "medicalHistory": "Updated medical history",
  "emergencyContact": "Jane Doe",
  "emergencyPhone": "+1234567891"
}
```

**Response** (200 OK): Updated patient object

---

### Update My Profile

**Endpoint**: `PUT /api/patients/me`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - User ID

**Request Body**: Same as Update Patient

**Response** (200 OK): Updated patient object

---

### Delete Patient

**Endpoint**: `DELETE /api/patients/{id}`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Patient ID

**Response** (204 No Content)

---

### Health Check

**Endpoint**: `GET /api/patients/health`

**Authentication**: ✅ Required

**Response** (200 OK):
```
Patient Service is running
```

---

## 👨‍⚕️ Doctor Service APIs

### Register Doctor

**Endpoint**: `POST /api/doctors/register`

**Authentication**: ❌ Public

**Description**: Registers both user account (in Auth Service) and doctor profile (in Doctor Service) in a single request.

**Request Body**:
```json
{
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
}
```

**Validation**:
- Username: 3-100 characters
- Email: Valid email format
- Password: Minimum 6 characters
- First name: Required
- Last name: Required
- License number: Must be unique (if provided)

**Response** (201 Created):
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "userId": 2,
  "username": "dr_smith",
  "email": "dr.smith@example.com",
  "role": "DOCTOR",
  "doctorId": 1,
  "firstName": "Jane",
  "lastName": "Smith",
  "specialization": "Psychiatry",
  "licenseNumber": "LIC123456",
  "phone": "+1234567890",
  "consultationFee": 150.00,
  "bio": "Experienced psychiatrist with 10 years of practice",
  "yearsOfExperience": 10,
  "createdAt": "2024-12-23T10:00:00"
}
```

---

### Get Doctor by ID

**Endpoint**: `GET /api/doctors/{id}`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Doctor ID

**Response** (200 OK):
```json
{
  "id": 1,
  "userId": 2,
  "firstName": "Jane",
  "lastName": "Smith",
  "specialization": "Psychiatry",
  "licenseNumber": "LIC123456",
  "phone": "+1234567890",
  "consultationFee": 150.00,
  "bio": "Experienced psychiatrist with 10 years of practice",
  "yearsOfExperience": 10,
  "createdAt": "2024-12-23T10:00:00",
  "updatedAt": "2024-12-23T10:00:00"
}
```

---

### Get Doctor by User ID

**Endpoint**: `GET /api/doctors/user/{userId}`

**Authentication**: ✅ Required

**Path Parameters**:
- `userId` (Long) - User ID

**Response**: Same as Get Doctor by ID

---

### Get My Profile

**Endpoint**: `GET /api/doctors/me`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - User ID

**Response**: Same as Get Doctor by ID

---

### Get All Doctors

**Endpoint**: `GET /api/doctors`

**Authentication**: ✅ Required

**Response** (200 OK): Array of doctor objects

---

### Update Doctor

**Endpoint**: `PUT /api/doctors/{id}`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Doctor ID

**Request Body**:
```json
{
  "specialization": "Clinical Psychiatry",
  "phone": "+1234567890",
  "consultationFee": 175.00,
  "bio": "Updated bio",
  "yearsOfExperience": 12
}
```

**Response** (200 OK): Updated doctor object

---

### Update My Profile

**Endpoint**: `PUT /api/doctors/me`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - User ID

**Request Body**: Same as Update Doctor

**Response** (200 OK): Updated doctor object

---

### Delete Doctor

**Endpoint**: `DELETE /api/doctors/{id}`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Doctor ID

**Response** (204 No Content)

---

### Health Check

**Endpoint**: `GET /api/doctors/health`

**Authentication**: ✅ Required

**Response** (200 OK):
```
Doctor Service is running
```

---

## 📅 Doctor Availability APIs

### Create Availability

**Endpoint**: `POST /api/doctors/{doctorId}/availability`

**Authentication**: ✅ Required

**Path Parameters**:
- `doctorId` (Long) - Doctor ID

**Request Body**:
```json
{
  "startTime": "2024-12-25T09:00:00",
  "endTime": "2024-12-25T17:00:00",
  "isAvailable": true
}
```

**Response** (201 Created):
```json
{
  "id": 1,
  "doctorId": 1,
  "startTime": "2024-12-25T09:00:00",
  "endTime": "2024-12-25T17:00:00",
  "isAvailable": true,
  "isBooked": false,
  "createdAt": "2024-12-23T10:00:00",
  "updatedAt": "2024-12-23T10:00:00"
}
```

---

### Get Availability by Doctor ID

**Endpoint**: `GET /api/doctors/{doctorId}/availability`

**Authentication**: ✅ Required

**Path Parameters**:
- `doctorId` (Long) - Doctor ID

**Response** (200 OK): Array of availability objects

---

### Get Available Slots

**Endpoint**: `GET /api/doctors/{doctorId}/availability/available`

**Authentication**: ✅ Required

**Path Parameters**:
- `doctorId` (Long) - Doctor ID

**Query Parameters**:
- `startDate` (DateTime, optional) - Start date filter (default: today)
- `endDate` (DateTime, optional) - End date filter (default: 30 days from start)

**Example**:
```
GET /api/doctors/1/availability/available?startDate=2024-12-25T00:00:00&endDate=2025-01-25T00:00:00
```

**Response** (200 OK): Array of available slots (where `isAvailable=true` and `isBooked=false`)

---

### Mark Availability as Booked

**Endpoint**: `PUT /api/doctors/availability/{id}/book`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Availability ID

**Response** (200 OK): Updated availability object with `isBooked=true`

---

### Mark Availability as Available

**Endpoint**: `PUT /api/doctors/availability/{id}/unbook`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Availability ID

**Response** (200 OK): Updated availability object with `isBooked=false`

---

### Delete Availability

**Endpoint**: `DELETE /api/doctors/availability/{id}`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Availability ID

**Response** (204 No Content)

---

## 📋 Appointment Service APIs

### Book Appointment

**Endpoint**: `POST /api/appointments`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - Patient User ID (must match JWT token)

**Request Body**:
```json
{
  "doctorId": 1,
  "availabilityId": 5,
  "notes": "First consultation for anxiety"
}
```

**Validation**:
- `doctorId`: Required
- `availabilityId`: Required
- `notes`: Optional

**Response** (201 Created):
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
  "createdAt": "2024-12-23T10:05:00",
  "updatedAt": "2024-12-23T10:05:00"
}
```

**Status Values**: `PENDING`, `CONFIRMED`, `CANCELLED`, `COMPLETED`, `NO_SHOW`

---

### Get All Appointments

**Endpoint**: `GET /api/appointments`

**Authentication**: ✅ Required

**Response** (200 OK): Array of appointment objects

---

### Get Appointment by ID

**Endpoint**: `GET /api/appointments/{id}`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Appointment ID

**Response** (200 OK): Appointment object

---

### Get My Appointments

**Endpoint**: `GET /api/appointments/mine`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - Patient User ID

**Response** (200 OK): Array of patient's appointments

---

### Get Doctor Appointments

**Endpoint**: `GET /api/appointments/doctor/me`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - Doctor User ID

**Response** (200 OK): Array of doctor's appointments

---

### Confirm Appointment

**Endpoint**: `PUT /api/appointments/{id}/confirm`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Appointment ID

**Headers**:
- `X-User-Id` (Long) - Doctor User ID (must own the appointment)

**Response** (200 OK): Updated appointment with `status=CONFIRMED`

---

### Cancel Appointment

**Endpoint**: `PUT /api/appointments/{id}/cancel`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Appointment ID

**Headers**:
- `X-User-Id` (Long) - Patient User ID (must own the appointment)

**Request Body**:
```json
{
  "reason": "Schedule conflict"
}
```

**Response** (200 OK): Updated appointment with `status=CANCELLED`

**Note**: May trigger penalty calculation if cancelled within 24 hours of appointment time.

---

### Complete Appointment

**Endpoint**: `PUT /api/appointments/{id}/complete`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Appointment ID

**Headers**:
- `X-User-Id` (Long) - Doctor User ID (must own the appointment)

**Response** (200 OK): Updated appointment with `status=COMPLETED`

---

### Mark as No Show

**Endpoint**: `PUT /api/appointments/{id}/noshow`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Appointment ID

**Headers**:
- `X-User-Id` (Long) - Doctor User ID (must own the appointment)

**Response** (200 OK): Updated appointment with `status=NO_SHOW`

---

### Get Cancellation History

**Endpoint**: `GET /api/appointments/{id}/cancellation`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Appointment ID

**Response** (200 OK):
```json
{
  "id": 1,
  "appointmentId": 1,
  "cancelledBy": "PATIENT",
  "reason": "Schedule conflict",
  "cancelledAt": "2024-12-23T11:00:00",
  "hoursBeforeAppointment": 48,
  "penaltyType": "NONE",
  "penaltyAmount": 0.00,
  "appointmentFee": 150.00
}
```

---

### Get My Cancellations

**Endpoint**: `GET /api/appointments/cancellations/mine`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - Patient User ID

**Response** (200 OK): Array of cancellation history objects

---

### Health Check

**Endpoint**: `GET /api/appointments/health`

**Authentication**: ✅ Required

**Response** (200 OK):
```
Appointment Service is running
```

---

## 💳 Payment Service APIs

### Create Payment

**Endpoint**: `POST /api/payments`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - Patient User ID

**Request Body**:
```json
{
  "appointmentId": 1,
  "amount": 150.00,
  "paymentType": "APPOINTMENT_FEE",
  "paymentMethod": "CREDIT_CARD",
  "transactionId": "TXN123456"
}
```

**Payment Types**: `APPOINTMENT_FEE`, `PENALTY`, `REFUND`

**Response** (201 Created):
```json
{
  "id": 1,
  "patientId": 1,
  "appointmentId": 1,
  "amount": 150.00,
  "paymentType": "APPOINTMENT_FEE",
  "paymentMethod": "CREDIT_CARD",
  "transactionId": "TXN123456",
  "status": "PENDING",
  "createdAt": "2024-12-23T10:10:00",
  "updatedAt": "2024-12-23T10:10:00"
}
```

**Status Values**: `PENDING`, `COMPLETED`, `FAILED`, `REFUNDED`

---

### Process Payment

**Endpoint**: `POST /api/payments/{id}/process`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Payment ID

**Request Body**:
```json
{
  "transactionId": "TXN123456",
  "paymentMethod": "CREDIT_CARD"
}
```

**Response** (200 OK): Updated payment with `status=COMPLETED`

---

### Mark Payment as Failed

**Endpoint**: `PUT /api/payments/{id}/fail`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Payment ID

**Response** (200 OK): Updated payment with `status=FAILED`

---

### Refund Payment

**Endpoint**: `PUT /api/payments/{id}/refund`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Payment ID

**Response** (200 OK): Updated payment with `status=REFUNDED`

---

### Get Payment by ID

**Endpoint**: `GET /api/payments/{id}`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Payment ID

**Response** (200 OK): Payment object

---

### Get My Payments

**Endpoint**: `GET /api/payments/mine`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - Patient User ID

**Response** (200 OK): Array of patient's payments

---

### Get Payments by Appointment

**Endpoint**: `GET /api/payments/appointment/{appointmentId}`

**Authentication**: ✅ Required

**Path Parameters**:
- `appointmentId` (Long) - Appointment ID

**Response** (200 OK): Array of payments for the appointment

---

### Health Check

**Endpoint**: `GET /api/payments/health`

**Authentication**: ✅ Required

**Response** (200 OK):
```
Payment Service is running
```

---

## ⚠️ Penalty Service APIs

### Process Penalty Payment

**Endpoint**: `POST /api/penalties/{id}/pay`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Penalty ID

**Request Body**:
```json
{
  "transactionId": "TXN123456",
  "paymentMethod": "CREDIT_CARD"
}
```

**Response** (200 OK): Updated penalty object

---

### Waive Penalty

**Endpoint**: `PUT /api/penalties/{id}/waive`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Penalty ID

**Response** (200 OK): Updated penalty with waived status

---

### Get Penalty by ID

**Endpoint**: `GET /api/penalties/{id}`

**Authentication**: ✅ Required

**Path Parameters**:
- `id` (Long) - Penalty ID

**Response** (200 OK): Penalty object

---

### Get My Penalties

**Endpoint**: `GET /api/penalties/mine`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - Patient User ID

**Response** (200 OK): Array of patient's penalties

---

### Get My Pending Penalties

**Endpoint**: `GET /api/penalties/mine/pending`

**Authentication**: ✅ Required

**Headers**:
- `X-User-Id` (Long) - Patient User ID

**Response** (200 OK): Array of patient's pending penalties

---

### Get Penalties by Appointment

**Endpoint**: `GET /api/penalties/appointment/{appointmentId}`

**Authentication**: ✅ Required

**Path Parameters**:
- `appointmentId` (Long) - Appointment ID

**Response** (200 OK): Array of penalties for the appointment

---

## 📧 Notification Service APIs

### Get Notifications by Recipient

**Endpoint**: `GET /api/notifications/recipient/{recipientId}`

**Authentication**: ✅ Required

**Path Parameters**:
- `recipientId` (Long) - Patient or Doctor ID

**Response** (200 OK):
```json
[
  {
    "id": 1,
    "recipientId": 1,
    "recipientType": "PATIENT",
    "recipientEmail": "john@example.com",
    "notificationType": "APPOINTMENT_CREATED",
    "subject": "Appointment Confirmation",
    "message": "Your appointment is scheduled for...",
    "status": "SENT",
    "appointmentId": 1,
    "createdAt": "2024-12-23T10:05:00",
    "sentAt": "2024-12-23T10:05:01"
  }
]
```

**Notification Types**: `APPOINTMENT_CREATED`, `APPOINTMENT_CONFIRMED`, `APPOINTMENT_CANCELLED`, `APPOINTMENT_COMPLETED`

**Status Values**: `PENDING`, `SENT`, `FAILED`

---

### Get Notifications by Appointment

**Endpoint**: `GET /api/notifications/appointment/{appointmentId}`

**Authentication**: ✅ Required

**Path Parameters**:
- `appointmentId` (Long) - Appointment ID

**Response** (200 OK): Array of notifications for the appointment

---

### Health Check

**Endpoint**: `GET /api/notifications/health`

**Authentication**: ✅ Required

**Response** (200 OK):
```
Notification Service is running
```

---

## 📋 Common Headers

### Required Headers

**For Protected Endpoints**:
```
Authorization: Bearer <jwt-token>
```

**For User-Specific Endpoints**:
```
Authorization: Bearer <jwt-token>
X-User-Id: <user-id>
```

**Content Type** (for POST/PUT requests):
```
Content-Type: application/json
```

---

## ❌ Error Responses

### 400 Bad Request
```json
{
  "timestamp": "2024-12-23T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation error message",
  "path": "/api/patients/register"
}
```

### 401 Unauthorized
```json
{
  "timestamp": "2024-12-23T10:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Missing or invalid authentication token",
  "path": "/api/appointments"
}
```

### 404 Not Found
```json
{
  "timestamp": "2024-12-23T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Patient not found with ID: 999",
  "path": "/api/patients/999"
}
```

### 500 Internal Server Error
```json
{
  "timestamp": "2024-12-23T10:00:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Error message",
  "path": "/api/appointments"
}
```

---

## 📊 Status Codes

| Code | Description |
|------|-------------|
| 200 | OK - Request successful |
| 201 | Created - Resource created successfully |
| 204 | No Content - Request successful, no response body |
| 400 | Bad Request - Invalid request data |
| 401 | Unauthorized - Missing or invalid authentication |
| 403 | Forbidden - Insufficient permissions |
| 404 | Not Found - Resource not found |
| 500 | Internal Server Error - Server error |

---

## 🔄 Complete Flow Example

### 1. Register Patient
```bash
POST http://localhost:8080/api/patients/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "dateOfBirth": "1990-01-15"
}
```

**Response**: Returns JWT token + patient details

### 2. Book Appointment
```bash
POST http://localhost:8080/api/appointments
Authorization: Bearer <token-from-step-1>
X-User-Id: 1
Content-Type: application/json

{
  "doctorId": 1,
  "availabilityId": 5,
  "notes": "First consultation"
}
```

**Response**: Returns appointment details

### 3. Create Payment
```bash
POST http://localhost:8080/api/payments
Authorization: Bearer <token>
X-User-Id: 1
Content-Type: application/json

{
  "appointmentId": 1,
  "amount": 150.00,
  "paymentType": "APPOINTMENT_FEE",
  "paymentMethod": "CREDIT_CARD"
}
```

**Response**: Returns payment details

### 4. Process Payment
```bash
POST http://localhost:8080/api/payments/1/process
Authorization: Bearer <token>
Content-Type: application/json

{
  "transactionId": "TXN123456",
  "paymentMethod": "CREDIT_CARD"
}
```

**Response**: Returns updated payment with `status=COMPLETED`

---

## 📝 Notes

1. **Base URL**: All requests should go to `http://localhost:8080` (Gateway)
2. **JWT Token**: Valid for 1 hour, refresh by logging in again
3. **X-User-Id Header**: Gateway extracts this from JWT token, but you can also provide it explicitly
4. **Service Discovery**: Gateway automatically routes requests to appropriate services via Eureka
5. **CORS**: Gateway is configured to accept requests from any origin (update for production)
6. **Rate Limiting**: Not implemented (consider adding for production)

---

## 🧪 Testing

Use the provided Postman collections:
- `Auth-Service-Postman-Collection.json`
- `Patient-Service-Postman-Collection.json`
- `Doctor-Service-Postman-Collection.json`
- `Appointment-Service-Postman-Collection.json`
- `Payment-Service-Postman-Collection.json`
- `Notification-Service-Postman-Collection.json`
- `Gateway-Service-Postman-Collection.json`
- `Complete-Gateway-Testing-Collection.json`

---

**Last Updated**: December 2024

