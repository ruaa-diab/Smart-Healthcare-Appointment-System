# Smart Healthcare Appointment System

A backend for a clinic: patients book appointments, doctors write prescriptions and medical notes, and admins manage everyone. It was the final project of my backend internship at Exalt Technologies in summer 2025.

42 REST endpoints, 3 roles, 20 permissions.

## Who can do what

Medical data is the reason this project is mostly about access. Each role is a set of small permissions (`prescription:create`, `medical_record:read` and so on), not one big switch:

| | Patients | Doctors | Appointments | Medical records | Prescriptions |
|---|---|---|---|---|---|
| **Patient** | own profile | search | book, see, cancel | read own | read own |
| **Doctor** | read, update | | see, complete | read, write | read, write |
| **Admin** | everything | everything | everything | everything | everything |

Login returns a JWT. Tokens are stored too, so logging out makes them stop working.

## Booking without conflicts

A booking is refused when the slot is already taken, when the date is in the past, or when the patient already has another appointment at that time. Every attempt is logged, with the reason if it fails. The logging lives in one aspect (Spring AOP), so the booking code itself stays clean.

Checking first and saving second isn't enough. If two patients press Book at the same moment, both can see the slot as free. So the database has the last word: a unique constraint on doctor, date and time lets only one of them in, and the other gets a `409 Conflict` with "Time slot already taken".

[One test](src/test/java/com/example/healthcaresystem/concurrency/DoubleBookingConcurrencyTest.java) sends 50 bookings for the same slot at once to a real PostgreSQL. Exactly one has to succeed.

## Two databases

```mermaid
flowchart LR
  A[Client] -->|JWT| B[Spring Boot API]
  B --> C[(PostgreSQL<br/>users, doctors, appointments)]
  B --> D[(MongoDB<br/>medical records, prescriptions)]
  B -.-> E[Ehcache<br/>doctors, patients]
```

Users and appointments are full of relations, so they're in PostgreSQL. A medical record is a growing list of notes and lab results that looks different for every patient, which fits a MongoDB document better. Doctor and patient lookups are cached, and the cache is cleared when something changes.

## Running it

You only need [Docker](https://docs.docker.com/get-docker/).

```bash
git clone https://github.com/ruaa-diab/Smart-Healthcare-Appointment-System.git
cd Smart-Healthcare-Appointment-System
docker-compose up --build
```

This starts the API on http://localhost:8080 together with both databases. Your data stays between restarts.

The first start creates an admin for local use:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"admin123"}'
```

Send the token you get back as `Authorization: Bearer <token>`. The database password in `docker-compose.yml` is also only for running it on your own machine.

## Trying the endpoints

There's a [Postman workspace](https://ruaadiab2002-2163410.postman.co/workspace/ruaa-diab's-Workspace~9f85483d-e112-4094-8bbe-82f4171988f1/collection/47588585-977fbbed-44e8-4f30-bdcb-10e0e5bf33cc?action=share&creator=47588585) with ready requests for each role, and an [API document](https://docs.google.com/document/d/1NphvIC7lKgJhlwKG2V4b5S1Xe2RM5sr8AvGT4SeDSXM/edit?usp=sharing) with examples of every request and response.

| Path | For |
|---|---|
| `/api/v1/auth` | login and logout |
| `/api/v1/admin` | managing doctors, patients and availability |
| `/api/v1/doctor` | appointments, notes, lab results, prescriptions |
| `/api/v1/patient` | searching doctors, booking, own records |

## Tests

JUnit and Mockito tests cover booking, 50 patients competing for one slot, cancelling, slot availability, access denied cases and doctor management. I also load-tested the API with JMeter to find where it starts to fail.

## Built with

Java 17, Spring Boot 3.5, Spring Security, Spring Data JPA and MongoDB, Hibernate, Ehcache, PostgreSQL 15, MongoDB 7, Docker Compose.
