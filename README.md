Project Overview

The Smart Healthcare Appointment System is a Spring Boot 3 application for managing patients, doctors, appointments, prescriptions, and medical records. It integrates Spring concepts (IoC, DI, Bean Lifecycle, AOP, Security, Testing) and uses both relational databases (MySQL/Postgres) and NoSQL (MongoDB).

Features

Role-based Authentication & Authorization (Admin, Doctor, Patient)

Doctor & Patient Management

Appointment Booking & Management (with double-booking prevention)

Prescription & Medical Record Storage (MongoDB)

Logging using Spring AOP

JUnit + Mockito tests for critical functionality

Technologies

Backend: Spring Boot 3, Spring Security, Spring Data JPA, Spring Data MongoDB

Databases: MySQL/Postgres (relational), MongoDB (NoSQL)

Testing: JUnit, Mockito

Caching: Hibernate 1st & 2nd level caching for doctor data

Frontend: Postman (API testing)

Setup Instructions

Clone the repository

git clone https://github.com/your-username/smart-healthcare-system.git
cd smart-healthcare-system


Configure databases

Create a MySQL/Postgres database for doctors, patients, appointments.

Create a MongoDB database for prescriptions and medical_records.

Update application.properties or application.yml with your DB credentials.

Build and run the project using Maven

mvn clean install
mvn spring-boot:run


Login using the default Admin account

Endpoint: POST http://localhost:8080/api/v1/auth/login

Payload:

{
  "email": "admin@example.com",
  "password": "admin123"
}


API Testing

Use Postman to interact with the endpoints.
Documentation

Full documentation can be found here:
https://docs.google.com/document/d/1NphvIC7lKgJhlwKG2V4b5S1Xe2RM5sr8AvGT4SeDSXM/edit?usp=sharing


