# Employee Service

REST microservice for managing employees.

## Stack

- Java 17
- Spring Boot 2.7.18 (Web, Data JPA, Validation, Actuator)
- MySQL 8.0 (runtime) + H2 (tests only) + Flyway migrations
- MapStruct (entity/DTO mapping) + Lombok
- springdoc-openapi (Swagger UI)
- Micrometer + Prometheus (metrics), liveness/readiness probes
- JUnit 5 + Mockito + AssertJ + MockMvc
- JaCoCo (coverage report)
- Docker / Docker Compose
- Spring Security (HTTP Basic)

## Prerequisites

- JDK 17
- Maven 3.8+ (or use a wrapper; this project was built with `scoop install maven` on Windows)
- Docker + Docker Compose (needed to run the app locally unless you already have a MySQL instance; `mvn test` does **not** need Docker — it runs against H2)

## Running locally (recommended: Docker Compose)

```bash
docker compose up -d --build
```

This starts MySQL 8.0 (with a `healthcheck`) and the service (waits for MySQL to be healthy before starting), builds the image as a multi-stage Maven build + `eclipse-temurin:17-jre-alpine` runtime, and exposes the app on port 8080 with a container `HEALTHCHECK` hitting `/actuator/health`.

To build/run manually without compose:

```bash
docker build -t employee-service:local .
docker run -d -p 8080:8080 --name employee-service employee-service:local
```

## Running locally without Docker

Start just the database (`docker compose up -d mysql`), then `mvn spring-boot:run`. `DB_HOST`/`DB_PORT`/`DB_NAME`/`DB_USERNAME`/`DB_PASSWORD` env vars override the connection if your MySQL isn't the `docker-compose.yml` one (defaults: `localhost:3306/employeedb`, user/password `employee`).

The app starts on `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui.html` (open, no auth)
- OpenAPI JSON: `http://localhost:8080/v3/api-docs` (open, no auth)
- Health/liveness/readiness: `http://localhost:8080/actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness` (open, no auth)
- Metrics: `http://localhost:8080/actuator/prometheus`, `/actuator/metrics` (require HTTP Basic auth, unlike health/info)
- All `/v1/employees/**` endpoints require HTTP Basic auth — default `admin`/`admin`, overridable via `SECURITY_USERNAME`/`SECURITY_PASSWORD` env vars (e.g. `curl -u admin:admin http://localhost:8080/v1/employees`)

## Postman collection

Import `postman/employee-service.postman_collection.json` into Postman. It covers all 6 endpoints plus error cases (404, 400, 401, 413) and the health check, using `baseUrl`/`apiUsername`/`apiPassword` collection variables (defaults: `http://localhost:8080`, `admin`/`admin`) applied via collection-level Basic Auth.

## Tests

```bash
mvn test
```

Includes:
- `EmployeeServiceImplTest` (Mockito) — business rules: batch creation, partial update, search, error cases.
- `EmployeeControllerTest` (`@WebMvcTest` + MockMvc, security filters disabled) — HTTP status codes, payload validation.
- `EmployeeRepositoryTest` (`@DataJpaTest`) — partial name search, sorting, optimistic locking conflict, automatic timestamp.
- `SecurityIntegrationTest` (`@SpringBootTest`, real embedded server + `TestRestTemplate`) — 401/403 as `ApiError`, 200 with correct creds, liveness/readiness open, metrics require auth, Swagger/health stay open.
- `RateLimitFilterTest`, `CorrelationIdFilterTest`, `IdempotencyFilterTest` — plain unit tests for the custom servlet filters.
- `EmployeeServiceApplicationTests` — context load.

Coverage report (JaCoCo): `target/site/jacoco/index.html` after `mvn test`.

## "Employee" model

| Field | Type | Notes |
|---|---|---|
| id | Long | auto-generated |
| firstName | String | required |
| middleName | String | optional |
| paternalLastName | String | required |
| maternalLastName | String | optional |
| age | Integer | required, 0-120 |
| sex | enum `MALE/FEMALE/OTHER/UNSPECIFIED` | optional, defaults to `UNSPECIFIED` |
| birthDate | LocalDate | required, `dd-MM-yyyy` format, must be in the past |
| position | String | required |
| registrationDate | LocalDateTime | set automatically on creation (Hibernate `@CreationTimestamp`) |
| active | boolean | defaults to `true` when not provided |

## Endpoints

Base path: `/v1/employees`

| Method | Path | Description |
|---|---|---|
| GET | `/v1/employees?page=&size=&sortBy=&direction=` | List employees, paginated and sorted (default `size=20`, max `size=100`) |
| GET | `/v1/employees/{id}` | Get employee by id (404 if not found) |
| POST | `/v1/employees` | Create one or more employees (JSON array body, 201) |
| PUT | `/v1/employees/{id}` | Update all or some fields (merges non-null fields) |
| DELETE | `/v1/employees/{id}` | Delete by id (204) |
| GET | `/v1/employees/search?name=&page=&size=&sortBy=&direction=` | Case-insensitive partial match across all name fields, paginated and sorted |

`GET` list/search responses use a small custom `PageResponse` shape (not Spring Data's raw `Page`/`PageImpl`, which isn't a documented stable contract): `{ "content": [...], "page": 0, "size": 20, "totalElements": N, "totalPages": N }`.

`POST` accepts an optional `Idempotency-Key` header: a retried request with the same key returns the exact same response (status + body) instead of creating a duplicate batch; without the header, behavior is unchanged. Every response also carries an `X-Request-Id` header (echoed back if the caller sent one, generated otherwise) that also appears in server logs and in the `requestId` field of any `ApiError` body, for correlating a specific failure with the logs.

`sortBy` is an enum allow-list (`ID`, `FIRST_NAME`, `PATERNAL_LAST_NAME`, `AGE`, `BIRTH_DATE`, `REGISTRATION_DATE`; default `ID`), `direction` is `ASC`/`DESC` (default `ASC`) — an invalid value for either returns 400 rather than binding to an arbitrary/unsafe property name.

### Examples

All examples below need `-u admin:admin` (or whatever `SECURITY_USERNAME`/`SECURITY_PASSWORD` were set to) — every `/v1/employees/**` request requires it.

**Create (one or many, always as an array):**
```bash
curl -u admin:admin -X POST http://localhost:8080/v1/employees \
  -H "Content-Type: application/json" \
  -d '[
    {"firstName":"Maria","paternalLastName":"Gonzalez","age":32,"sex":"FEMALE","birthDate":"10-01-1994","position":"Developer"},
    {"firstName":"Juan","paternalLastName":"Martinez","age":42,"sex":"MALE","birthDate":"20-03-1984","position":"Manager"}
  ]'
```

**Partial update** (omit a field to leave it unchanged; send `middleName`/`maternalLastName` as `null` to explicitly clear them):
```bash
curl -u admin:admin -X PUT http://localhost:8080/v1/employees/1 \
  -H "Content-Type: application/json" \
  -d '{"position":"Senior Developer","middleName":null}'
```

**Search (page 2, 10 per page, sorted by age descending):**
```bash
curl -u admin:admin "http://localhost:8080/v1/employees/search?name=mar&page=1&size=10&sortBy=AGE&direction=DESC"
```

## Project structure

```
src/main/java/com/chernov/employeeservice/
  api/                        inbound/driving side (what callers see)
    controller/                 EmployeeController (REST)
    dto/request/                EmployeeRequest, EmployeeUpdateRequest, EmployeeSortField
    dto/response/               EmployeeResponse, PageResponse<T>
    dto/exception/              ApiError (error response DTO, record)
    exception/                  GlobalExceptionHandler, ApiErrorAuthenticationHandlers (401/403 as ApiError)
  domain/                     business logic, independent of transport/HTTP
    entity/                      Employee (JPA entity, no public setters/@Builder), Sex (enum)
    service/ (+ impl/)           EmployeeService
    repository/                  EmployeeRepository (Spring Data JPA)
    exception/                   EmployeeNotFoundException, InvalidEmployeeDataException
    constants/                   EmployeeFieldLimits, EmployeeValidationMessages, PaginationDefaults
    util/                        AgeBirthDateConsistency
  infrastructure/             cross-cutting technical concerns
    config/                      OpenAPI, Jackson, Spring Security, request logging
    filter/                      CorrelationIdFilter, RequestSizeLimitFilter, RateLimitFilter, IdempotencyFilter
    validation/                  JsonNullableValueExtractor
  mapper/                     EmployeeMapper (MapStruct interface, entity <-> DTO), sits between api and domain
```

`EmployeeRequest`, `EmployeeResponse` and `ApiError` are Java records with a Lombok `@Builder`; `EmployeeUpdateRequest` stays a Lombok class on purpose (its `JsonNullable` fields need real `@Builder.Default` initializers, which Lombok can't give a record component - see `INTERVIEW_QA.md`).