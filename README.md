# Smart Healthcare Appointment System

## Overview
The **Smart Healthcare Appointment System** is a Spring Boot 3 application for managing patients, doctors, appointments, prescriptions, and medical records. It uses **Postgres** for relational data and **MongoDB** for prescriptions & medical records. The project demonstrates key Spring concepts like IoC, DI, AOP, Security, and Testing.

## Features
- **Role-based Authentication & Authorization** (Admin, Doctor, Patient)
- **Doctor & Patient Management** with full CRUD operations
- **Appointment Booking & Management** with double-booking prevention
- **Prescription & Medical Record Storage** using MongoDB
- **Logging** using Spring AOP
- **Unit & Integration Tests** using JUnit and Mockito
- **Caching** with Hibernate first and second level caching for doctor data

## Prerequisites
- Docker and Docker Compose installed
- No additional setup required (Java, databases, etc.)

## Quick Start

### 1. Clone Repository
```bash
git clone https://github.com/your-username/smart-healthcare-system.git
cd smart-healthcare-system
```

### 2. Start All Services
```bash
docker-compose up --build
```

This automatically:
- Builds the Spring Boot backend image
- Starts Postgres and MongoDB containers
- Launches the application at **http://localhost:8080**

### 3. Login as Admin
```bash
POST http://localhost:8080/api/v1/auth/login

Payload:
{
  "email": "admin@example.com",
  "password": "admin123"
}
```

**Important:** Use the returned JWT token in the Authorization header (`Bearer <token>`) for all protected endpoints.

## API Testing Options

### Option 1: Postman Collections (Recommended)
**Import Collections:**
1. Open Postman → **Import** → **Link**
2. Paste: https://ruaadiab2002-2163410.postman.co/workspace/ruaa-diab's-Workspace~9f85483d-e112-4094-8bbe-82f4171988f1/collection/47588585-977fbbed-44e8-4f30-bdcb-10e0e5bf33cc?action=share&creator=47588585

**Available Collections:**
- **Admin Collection** - Doctor management, appointments, system reports
- **Doctor Collection** - Doctor-specific endpoints and patient interactions
- **Patient Collection** - Appointment booking, prescription viewing

*Collections include pre-configured URLs, request bodies, and expected responses.*

### Option 2: Documentation Reference
**Complete API Documentation:** https://docs.google.com/document/d/1NphvIC7lKgJhlwKG2V4b5S1Xe2RM5sr8AvGT4SeDSXM/edit?usp=sharing

Contains detailed endpoint descriptions, request/response examples, and testing scenarios.

## Docker Management

### Basic Commands
```bash
# Start services
docker-compose up --build

# Stop all services
docker-compose down

# View logs
docker-compose logs -f

# Rebuild after code changes
docker-compose up --build
```

### System Access
- **Application:** http://localhost:8080
- **Databases:** Internal container communication only

## Architecture

### Technology Stack
- **Backend:** Spring Boot 3, Spring Security, Spring Data JPA, Spring Data MongoDB
- **Databases:** PostgreSQL (relational data), MongoDB (documents)
- **Testing:** JUnit, Mockito
- **Security:** JWT-based authentication
- **Deployment:** Docker, Docker Compose

### Data Storage
- **PostgreSQL:** Patients, Doctors, Appointments (relational data)
- **MongoDB:** Prescriptions, Medical Records (document storage)
- **Caching:** Doctor data cached via Hibernate

### Security Model
- **JWT Authentication:** Token-based secure access
- **Role-based Authorization:** Admin, Doctor, Patient roles
- **Protected Endpoints:** Authorization required for sensitive operations

## Important Notes
- **Data Persistence:** All data persists between container restarts via Docker volumes
- **Network Communication:** Services communicate using container names (no localhost needed)
- **JWT Required:** Always include JWT token for protected endpoints
- **No External Dependencies:** Everything runs in Docker containers
