# user-service

MediCare's patient profiles and receptionist-to-doctor assignments. Spring Boot 4.2, Java 21, port **8082**. Owns the `users` schema (Flyway, `src/main/resources/db/migration`). Design document 9.4; SRS 4.2 and FR-APT-10.

## Status

The skeleton is in place: security (JWT verification), the internal API-key guard, health endpoints, the schema, entities, repositories and every endpoint below. Endpoints marked **stub** answer `501 Not implemented yet (FR-…)`, and each one's Javadoc lists the steps to implement it.

## Endpoints

Through the gateway (`/api/users/**`, `/api/patients/**`):

| Method and path | Who | FR | State |
|---|---|---|---|
| `GET /api/patients/me/profile` | PATIENT | FR-PAT-1, 2 | stub |
| `PUT /api/patients/me/profile` | PATIENT | FR-PAT-1, 2 | stub |
| `GET /api/patients/lookup?email=` | RECEPTIONIST, ADMIN | FR-PAT-4 | stub |
| `GET /api/patients?q=` | DOCTOR (treated patients) | FR-RX-3 | stub |
| `GET /api/patients/{id}/summary` | DOCTOR (treated only), ADMIN | FR-RX-3 | stub |
| `GET /api/users/admin/assignments` | ADMIN | FR-APT-10 | stub |
| `POST /api/users/admin/assignments` | ADMIN | FR-APT-10 | stub |
| `DELETE /api/users/admin/assignments/{receptionistId}/{doctorId}` | ADMIN | FR-APT-10 | stub |
| `GET /api/users/me/doctors` | RECEPTIONIST | FR-APT-9 | done |

Internal (`X-Api-Key`, never routed by the gateway):

| Method and path | Called by | State |
|---|---|---|
| `GET /api/internal/assignments/check?receptionistId=&doctorId=` | appointment-, clinic-doctor-service | done |
| `GET /api/internal/receptionists/{id}/doctors` | appointment-service | done |
| `GET /api/internal/patients/{id}/location` | clinic-doctor-service | stub |

It calls auth-service (`/api/internal/users/**`) for names and emails, and appointment-service (`/api/internal/appointments/treated*`) for "has this doctor treated this patient".

## Run

```bash
cp .env.example .env              # then set JWT_SECRET (same in every service) and API_KEY
./mvnw spring-boot:run            # Windows: mvnw.cmd spring-boot:run
./mvnw test
```

Needs PostgreSQL 16 with PostGIS (`docker compose -f .github/docker-compose.yml --project-directory . up -d postgres` from the workspace root).

## Layout

```
src/main/java/com/cdac/user/
├── UserServiceApplication.java
├── profile/       PatientProfile entity, repository (location as a Hibernate Spatial point), service, controller, DTOs
├── assignment/    ReceptionistAssignment entity, repository, service, controller, DTOs
├── internal/      InternalUserController + API-key guard (X-Api-Key)
├── client/        AuthServiceClient, AppointmentServiceClient (RestClient, short timeouts)
├── security/      SecurityConfig, JwtConfig (HS256 verify), CurrentUser, Role, JSON 401/403
└── common/        ApiResponse envelope, ApiException, GlobalExceptionHandler, PageResponse, health
```
