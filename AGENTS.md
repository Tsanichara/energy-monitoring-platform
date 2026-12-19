# Project guidance

## Structure

This repository contains independent Java 25 Spring Boot Maven applications, not a
single Maven reactor. Run Maven commands from the relevant service directory.
Check each service's `pom.xml` before changing dependencies: Spring Boot versions
are not identical across services.

| Service | Local port | Responsibility |
| --- | --- | --- |
| `user-service` | 8080 | Users, alert settings, and Flyway database migrations |
| `device-service` | 8081 | Devices and device ownership |
| `ingestion-service` | 8082 | Receives readings and publishes Kafka events |
| `usage-service` | 8083 | Stores and aggregates readings; generates alerts |
| `alert-service` | 8084 | Consumes alerts and sends email |
| `insight-service` | 8085 | Generates insights from usage data using Ollama |
| `api-gateway` | 9000 | Spring Cloud Gateway Web MVC routes and circuit breakers |

Use the existing controller, service, repository, DTO, and client organization
within each module. Keep changes scoped to the requested behavior.

## Local infrastructure

`docker-compose.yaml` starts MySQL, Kafka, Kafka UI, InfluxDB, Mailpit, and
Keycloak with its own MySQL database; the Spring applications run separately.
Compose and several services read credentials from the ignored root `.env`.
Never commit credentials or local service data.

- Kafka uses `localhost:9094` from host applications and `kafka:9092` from
  containers on the Compose network. Kafka UI is on port 8070.
- InfluxDB is on port 8072, with organization `homeenergy` and bucket
  `usage-bucket`. Mailpit uses SMTP port 1025 and UI port 8025.
- Prometheus scrapes `/actuator/prometheus` on each host-run service and the
  gateway. Metrics use the Spring application name as the `application` tag
  for the provisioned Grafana dashboard.
- Keycloak runs in development mode on port 8091 and reads its database and
  initial admin credentials from `.env`. Its MySQL data persists under
  `volume-data/mysql_keycloak_data`; changing initialization variables does
  not update credentials already stored in that database.
- The insight service is configured to use Ollama model `deepseek-coder` and
  does not pull it automatically. Model availability is an external prerequisite.
- The ingestion simulator can generate significant traffic; avoid starting
  extra instances or resetting Kafka offsets without explicit approval.

MySQL schema migrations are under `user-service/src/main/resources/db/migration`.
JPA schema generation is disabled in the database-backed services. Add a new
Flyway migration for schema changes rather than editing applied migrations, and
keep affected entities and services consistent.

## Contracts and behavior

- Preserve the singular HTTP paths `/api/v1/user`, `/api/v1/device`,
  `/api/v1/ingestion`, and `/api/v1/insight` when updating gateway routes or
  downstream controllers. Gateway routes forward to local service ports.
- Ingestion publishes `EnergyUsageEvent` to `energy-usage`; usage consumes it
  and writes Influx measurement `energy_usage`, tagged `deviceId`, with field
  `energyConsumed`. Keep event fields, serialization, and timestamps compatible
  between independently defined producer and consumer types.
- Usage publishes `AlertEvent` to `energy-alerts`; alert-service consumes it.
  Verify Kafka serialization and deserialization on both sides when changing
  event contracts or dependency versions.
- Usage calls user and device services through configured HTTP base URLs;
  insight calls usage. Keep clients, DTOs, response shapes, and route paths
  aligned when changing an API.
- Usage currently aggregates the previous hour every 10 seconds. Alerts can
  repeat across scheduled runs; do not assume deduplication.
- Gateway circuit breakers are created when their routes receive requests.
  The circuit-breaker actuator endpoint can be empty before a matching request.

## Validation

The user, device, ingestion, usage, and insight services expose Swagger UI at
`http://localhost:<service-port>/swagger-ui/index.html` and OpenAPI JSON at
`http://localhost:<service-port>/v3/api-docs` when running.
The gateway aggregates those documents at `http://localhost:9000/swagger-ui.html`.
It proxies usage documentation but does not currently route usage API calls.

Run the smallest relevant tests from the changed module, for example
`mvn test` or `mvn -Dtest=DeviceServiceRoutesTest test` from `api-gateway`.
Maven wrapper scripts are present in each module; use them if their wrapper
configuration is available locally. Integration and context-load tests may
require infrastructure, credentials, or other services. Report tests that
could not run rather than assuming they passed.

Add focused tests for changed behavior, especially HTTP paths and DTOs, Kafka
event compatibility, persistence and aggregation boundaries, and failure
handling. Existing context-load tests alone do not verify these contracts.
