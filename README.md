# CivicPulse Nexus - Milestone 1: Citizen & Grievance Management

Spring Boot microservices + React UI for citizen registration and grievance redressal.

## Services and ports
| Service | Port | Database |
|---|---|---|
| citizen-service | 8081 | civic_citizen_db |
| grievance-service | 8082 | civic_grievance_db |
| frontend (React + Vite) | 5173 | - |

## Prerequisites
JDK 25, Node.js, PostgreSQL 18, Git

## Setup
1. Run `database/setup.sql` in pgAdmin (creates user `civic_user` and both databases).
2. Start in this order, each in its own terminal:
   - `cd citizen-service` then `.\mvnw spring-boot:run`
   - `cd grievance-service` then `.\mvnw spring-boot:run`
   - `cd frontend` then `npm install` then `npm run dev`
3. Open http://localhost:5173

## API docs
- Citizen Service Swagger: http://localhost:8081/swagger-ui.html
- Grievance Service Swagger: http://localhost:8082/swagger-ui.html
- REST Client tests: `http-tests/citizen.http`, `http-tests/grievance.http`

## Tests
Run `.\mvnw test` inside each service folder.

## Features
Citizen registration with validation, grievance registration with automatic department routing, SLA calculation, assignment, status workflow, automatic and manual escalation, audit timeline, and a dashboard summary.

## Milestone 2: Certificate & Permit Management
| Service | Port | Database |
|---|---|---|
| service-management-service | 8083 | civic_service_db (schema service_mgmt) |

- Setup: create the database `civic_service_db` (owner `civic_user`). Flyway creates the tables on start.
- Signing key (not committed): in `service-management-service` run
  `keytool -genkeypair -alias civicpulse-signer -keyalg RSA -keysize 2048 -validity 3650 -storetype PKCS12 -keystore keys/civicpulse-signing.p12 -storepass changeit -dname "CN=CivicPulse Municipal Commissioner, O=CivicPulse, C=IN"`
- Dev users are chosen with the headers `X-User`, `X-Roles` and `X-Citizen-Id` (the React "Acting as" menu sets them).
- API paths: `/api/v1/applications`, `/api/v1/documents`, `/api/v1/certificates`, `/api/v1/permits`. API tests: `http-tests/service.http`. Swagger: http://localhost:8083/swagger-ui.html
- Flow: submit, upload documents, officer verifies, commissioner approves, signed PDF certificate issued, public verification, download log, trade-license expiry tracking.
- Tests: `.\mvnw test` in `service-management-service`.