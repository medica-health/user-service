# User Service

Spring Boot REST API for patient profiles. It runs in its own container and connects to a separate PostgreSQL container. Flyway creates the `users` schema and `users.patient_profiles` table on startup.

## Run with Docker Compose

```bash
cd user-service
cp .env.example .env
docker compose up --build
```

The API listens at `http://localhost:8082`; PostgreSQL listens at `localhost:5433` (database `cdac_db`, configurable with `POSTGRES_HOST_PORT`). The non-default host port avoids collisions with other local Medicare services using port 5432; containers communicate over Compose's private network. Port 8082 is bound to the local machine only.

Health check: `GET http://localhost:8082/actuator/health`

## Patient profile endpoints

For local Postman testing, Compose defaults `APP_AUTHENTICATION_REQUIRED=false`. In this mode, the GET/PUT endpoints use the reserved demo UUID (`DEV_USER_ID`, default `00000000-0000-0000-0000-000000000001`) unless `X-Demo-User-Id` selects a profile created by the local POST endpoint. No token is needed. This is strictly a local-development setting: any local client can select and modify demo profiles. Do not enable it in a shared or production environment.

The secure mode remains the application default (`APP_AUTHENTICATION_REQUIRED=true`). In that mode, both profile endpoints require a Bearer JWT whose `sub` is the UUID `userId` and whose `role` is `PATIENT`; the issuer and audience must match `JWT_ISSUER` and `JWT_AUDIENCE`.

### Add a patient profile (local testing)

```http
POST /api/patients
Content-Type: application/json
```

Send a profile body containing `phoneNumber` (at least four digits). The response contains two identifiers:

```text
userId: UUID supplied by auth-service in secure deployments (generated for local testing)
patientId: registration year + last four phone digits + global five-digit sequence
2026 + 6283 + 00011 = 2026628300011
```

On a fresh database, the patient ID sequence starts at `00001` and increments globally for each ID assigned; migrations continue after the last allocated number. This local endpoint creates a profile only, not an auth account, and is disabled when `APP_AUTHENTICATION_REQUIRED=true`. In a full deployment, auth-service provides the UUID `userId` as the token subject. The formatted `patientId` is a separate patient-facing identifier.

### Read your profile

`GET /api/patients/me/profile` creates and returns an empty profile on first access. In local mode, you can optionally supply `X-Demo-User-Id` to select a profile; Postman's `userId` collection variable is set automatically after adding a patient. A patient ID is assigned when a phone number with at least four digits is available.

### Replace/update your profile

```http
PUT /api/patients/me/profile
Content-Type: application/json
```

```json
{
  "dateOfBirth": "1990-04-15",
  "phoneNumber": "+91-9876543210",
  "gender": "FEMALE",
  "addressLine1": "12 Example Road",
  "addressLine2": "Apartment 4",
  "city": "Bengaluru",
  "state": "Karnataka",
  "postalCode": "560001",
  "country": "India",
  "emergencyContactName": "Example Contact",
  "emergencyContactPhone": "+91-9876543211",
  "lat": 12.9716,
  "lng": 77.5946
}
```

PUT replaces all editable profile fields; omitted/null fields are cleared. Send both `lat` and `lng`, or neither. Coordinates outside latitude `[-90, 90]` and longitude `[-180, 180]` are rejected with HTTP 400. A doctor or other non-patient role receives HTTP 403.

PUT is an upsert: it updates an existing profile or creates one if it does not exist. Use `POST /api/patients` when you want the local testing endpoint to create a distinct profile and assign both identifiers.

Successful requests use this response envelope:

```json
{
  "message": "Patient profile",
  "data": {
    "userId": "6d3be9c1-bc60-4f4d-a925-492ee1a19867",
    "patientId": "2026628300011",
    "dateOfBirth": "1990-04-15",
    "phoneNumber": "+91-9876543210",
    "gender": "FEMALE",
    "addressLine1": "12 Example Road",
    "addressLine2": "Apartment 4",
    "city": "Bengaluru",
    "state": "Karnataka",
    "postalCode": "560001",
    "country": "India",
    "emergencyContactName": "Example Contact",
    "emergencyContactPhone": "+91-9876543211",
    "lat": 12.9716,
    "lng": 77.5946
  }
}
```

## Internal location endpoint

`GET /api/internal/patients/{id}/location` returns a saved latitude/longitude for internal service use; `{id}` is the UUID `userId`. Supply `X-Api-Key` with the configured `INTERNAL_API_KEY`. It returns 404 if the profile or its location does not exist.

## Postman

Import `postman/user-service.postman_collection.json`. The profile requests need no token with the default local Compose configuration. Run `Add patient profile (local testing)` to create a profile and save both its UUID `userId` and formatted `patientId`; profile selection and internal-location lookup use `userId`. Set `internalApiKey`; the internal endpoint continues to require its API key.

## Build and tests

Java 21 and Maven are required for local builds:

```bash
mvn test
mvn spring-boot:run
```

Configuration can be supplied with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_ISSUER`, `JWT_AUDIENCE`, `INTERNAL_API_KEY`, `APP_AUTHENTICATION_REQUIRED`, and `DEV_USER_ID`.
