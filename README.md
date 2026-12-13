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


## Milestone 3: Welfare & Budget Management

| Service | Port | Database |
|---|---|---|
| welfare-service | 8084 | welfare_db |
| budget-service | 8085 | budget_db |
| api-gateway | 8080 | - |
| Keycloak (Docker) | 8180 | - |
| Kafka (Docker) | 9092 | - |

- Setup: create the databases `welfare_db` and `budget_db`. Flyway creates the tables on start. Start Kafka and Keycloak with `docker compose up -d`.
- Start order: Docker, then welfare-service, then budget-service, then api-gateway, then `npm run dev` in `frontend`. Each service runs with `.\mvnw spring-boot:run` in its own terminal.
- Flow: an officer enrolls a citizen (ELIGIBLE or REJECTED by 3 rules: scheme open, age, income). The officer activates the beneficiary, then creates a disbursement (6-rule compliance check, status PENDING). The commissioner approves it (PAID). welfare-service publishes `DisbursementPaidEvent` to Kafka topic `welfare.disbursement.paid` (key = department). budget-service consumes it and records an expense. The consumer is idempotent (`source_ref` is unique), and retries 3 times with a 2 second backoff.
- Budget status: below 80% HEALTHY, 80 to 94.9% WATCH, 95% and above CRITICAL. Fiscal year runs April to March (for example `2026-27`).
- Gateway: all M3 calls go through `http://localhost:8080` (`/api/welfare/**` and `/api/budgets/**`). The gateway forwards the JWT, and each service validates it.
- Roles (Keycloak realm `civicpulse`, client `civicpulse-web`):

| Action | Roles |
|---|---|
| Create scheme, activate scheme | ADMIN |
| Enroll, eligibility, activate beneficiary, create payment | ADMIN, OFFICER |
| Approve payment | COMMISSIONER |
| Suspend beneficiary | ADMIN, COMMISSIONER |
| Create budget, manual expense | ADMIN, COMMISSIONER |
| Read endpoints | ADMIN, COMMISSIONER, OFFICER |

- Verified: officer approve gives 403, a duplicate payment gives 422, an expense above the remaining budget gives 422, and the Kafka event is not lost when budget-service is stopped (it is consumed after restart).
- UI: the Welfare screen has 3 tabs (Eligibility and Enrollment, Beneficiaries, Fund Disbursement). The Budget screen shows a utilization dashboard.
- Tests: `.\mvnw test -Dtest=EligibilityServiceTest` in `welfare-service`.