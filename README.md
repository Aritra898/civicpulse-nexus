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