# Home Energy Tracker

Home Energy Tracker is a Spring Boot microservices project for collecting
simulated device energy readings, tracking usage, sending threshold alerts,
and generating AI-assisted insights. It includes an API gateway, event-driven
processing with Kafka, time-series storage with InfluxDB, and monitoring with
Prometheus and Grafana.

## Architecture

```text
Client -> API Gateway -> User / Device / Ingestion / Insight services
                         |      |         |             |
                       MySQL <- +         v             +-> Ollama
                                 Kafka: energy-usage    +-> Usage service
                                          |
                                          v
                                    Usage service <-> InfluxDB
                                          |
                                 Kafka: energy-alerts
                                          |
                              Alert service -> Mailpit + MySQL
```

Ingestion publishes readings to the `energy-usage` Kafka topic. The usage
service consumes them and writes them to InfluxDB. Every 10 seconds, it sums
the preceding hour of readings, looks up device owners and user thresholds,
and publishes an `energy-alerts` event when an enabled threshold is exceeded.
The alert service sends email through Mailpit and records the result in MySQL.
The insight service requests the last three days of usage and sends it to a
local Ollama model for an overview or savings tips.

| Application | Port | Purpose |
| --- | ---: | --- |
| User service | 8080 | User profiles and alert settings; runs Flyway migrations |
| Device service | 8081 | Device records and ownership |
| Ingestion service | 8082 | Accepts readings and publishes Kafka events |
| Usage service | 8083 | Stores and aggregates readings; generates alerts |
| Alert service | 8084 | Sends and records email alerts |
| Insight service | 8085 | Generates usage insights with Ollama |
| API gateway | 9000 | Routes public APIs, validates bearer tokens, and provides circuit breakers |

The applications are separate Maven projects. MySQL, Kafka, InfluxDB, Mailpit,
Keycloak, Prometheus, and Grafana run through Docker Compose; the Java
applications run on the host.

## Prerequisites

- JDK 25 and Maven
- Docker Desktop or Docker Engine with Docker Compose
- Ollama running locally, with the configured model installed, for insights

The gateway expects a Keycloak realm and client configured as described below.
The project is configured for local development, not production deployment.

## Local setup

### 1. Configure environment variables

Create a `.env` file in the repository root with your own values:

```dotenv
MYSQL_DATABASE=energy_monitoring_platform
MYSQL_ROOT_PASSWORD=replace_with_mysql_root_password
MYSQL_USER=energy_user
MYSQL_PASSWORD=replace_with_mysql_password

INFLUXDB_USERNAME=replace_with_influx_username
INFLUXDB_PASSWORD=replace_with_influx_password
INFLUXDB_TOKEN=replace_with_influx_token

KEYCLOAK_DB_ROOT_PASSWORD=replace_with_keycloak_db_root_password
KEYCLOAK_DB_USER=keycloak
KEYCLOAK_DB_PASSWORD=replace_with_keycloak_db_password
KEYCLOAK_ADMIN=replace_with_keycloak_admin_user
KEYCLOAK_ADMIN_PASSWORD=replace_with_keycloak_admin_password

GRAFANA_ADMIN_USER=replace_with_grafana_admin_user
GRAFANA_ADMIN_PASSWORD=replace_with_grafana_admin_password
```

The root `.env` is ignored by Git. Compose reads it for container
initialization, and the relevant Spring services import it for their database
and InfluxDB settings. Use values suitable for your environment; never commit
real credentials. Keeping the default MySQL database name is recommended:
`docker/mysql/init.sql` also refers to `energy_monitoring_platform`.

Database, InfluxDB, Keycloak admin, and Grafana initialization settings do not
automatically update existing accounts or data when `.env` changes. Existing
volumes and bind-mounted data persist across ordinary container restarts.

### 2. Start infrastructure

From the repository root:

```powershell
docker compose up -d
docker compose ps
```

Wait for MySQL, Kafka, InfluxDB, and Keycloak to start before using the
dependent services.

### 3. Set up Keycloak

1. Open `http://localhost:8091` and sign in to the administration console
   using `KEYCLOAK_ADMIN` and `KEYCLOAK_ADMIN_PASSWORD`.
2. Create the realm `het-security-realm`. The Compose configuration supports
   importing realm files from `docker/keycloak/realms`, but no realm export is
   included in the repository.
3. Create an OpenID Connect client, enable **Client authentication** and
   **Service accounts roles**, and save its client secret.

For Postman, request a token using **OAuth 2.0**, grant type **Client
Credentials**, and this access token URL:

```text
http://localhost:8091/realms/het-security-realm/protocol/openid-connect/token
```

Use the client ID and secret from Keycloak. Attach the resulting access token
as a bearer token when calling protected gateway routes. Alternatively, POST
to the token URL with HTTP Basic authentication using the client credentials
and an `application/x-www-form-urlencoded` body containing
`grant_type=client_credentials`.

### 4. Set up Ollama

Install and start Ollama, then pull the model used by the insight service:

```powershell
ollama pull deepseek-coder
```

The model is configured in `insight-service/src/main/resources/application.properties`
and is not downloaded automatically. Ollama is only required for insight
requests.

### 5. Start the applications

From the repository root, run each command in a separate terminal. Start the
user service first and wait for its Flyway migrations to complete before
starting the database-dependent device and alert services.

```powershell
mvn -f .\user-service\pom.xml spring-boot:run
mvn -f .\device-service\pom.xml spring-boot:run
mvn -f .\usage-service\pom.xml spring-boot:run
mvn -f .\alert-service\pom.xml spring-boot:run
mvn -f .\ingestion-service\pom.xml spring-boot:run
mvn -f .\insight-service\pom.xml spring-boot:run
mvn -f .\api-gateway\pom.xml spring-boot:run
```

**Simulator:** Both ingestion simulators start automatically. With the
default configuration, each schedules up to 1,000 requests every five
seconds; their device IDs are generated independently of the records in
MySQL. This can create substantial traffic and Kafka backlog, and readings
for nonexistent devices cannot be associated with users. Adjust the
`simulation.*` properties in the ingestion service for your local environment.

## API reference

The gateway is available at `http://localhost:9000`. User, device, ingestion,
and insight routes below are available through the gateway and require a bearer
token. The usage API is called directly on port 8083 by the insight service;
it has documentation in the gateway UI but no gateway API route.

| Service | Method | Path |
| --- | --- | --- |
| User | POST | `/api/v1/user` |
| User | GET, PUT, DELETE | `/api/v1/user/{id}` |
| Device | POST | `/api/v1/device/create` |
| Device | GET, PUT, DELETE | `/api/v1/device/{id}` |
| Device | GET | `/api/v1/device/user/{userId}` |
| Ingestion | POST | `/api/v1/ingestion` |
| Insight | GET | `/api/v1/insight/overview/{userId}` |
| Insight | GET | `/api/v1/insight/savings-tips/{userId}` |
| Usage, direct only | GET | `/api/v1/usage/{userId}?days=3` |

The usage endpoint defaults to three days when `days` is omitted. A reading
submitted to the ingestion endpoint has this shape:

```json
{
  "deviceId": 1,
  "energyConsumed": 1.25,
  "timestamp": "2026-01-01T12:00:00Z"
}
```

Use a current timestamp and an existing device ID to include the reading in
current usage and alert calculations. User and device request schemas are
available in Swagger UI. Device types are `SPEAKER`, `CAMERA`, `LIGHT`,
`THERMOSTAT`, `LOCK`, and `DOORBELL`.

For a local test, create a user with `POST /api/v1/user`:

```json
{
  "firstName": "Demo",
  "lastName": "User",
  "email": "demo@example.com",
  "address": "Example address",
  "alert": true,
  "alertThreshold": 100
}
```

Then create a device with `POST /api/v1/device/create`, replacing `userId`
with the ID returned by the user request:

```json
{
  "name": "Living room light",
  "type": "LIGHT",
  "location": "Living room",
  "userId": 1
}
```

Use the returned device ID in a reading. The direct usage endpoint can then
show its aggregated readings once they have been consumed from Kafka.

### Swagger and service tools

| Tool | Local URL |
| --- | --- |
| Gateway Swagger UI | http://localhost:9000/swagger-ui.html |
| User Swagger UI | http://localhost:8080/swagger-ui/index.html |
| Device Swagger UI | http://localhost:8081/swagger-ui/index.html |
| Ingestion Swagger UI | http://localhost:8082/swagger-ui/index.html |
| Usage Swagger UI | http://localhost:8083/swagger-ui/index.html |
| Insight Swagger UI | http://localhost:8085/swagger-ui/index.html |
| Kafka UI | http://localhost:8070 |
| InfluxDB | http://localhost:8072 |
| Mailpit | http://localhost:8025 |
| Keycloak | http://localhost:8091 |
| Prometheus targets | http://localhost:9090/targets |
| Grafana | http://localhost:3000 |

Each application exposes Prometheus metrics at
`http://localhost:<port>/actuator/prometheus`. The gateway also exposes its
circuit breaker status at `http://localhost:9000/actuator/circuitbreakers`;
breakers appear after their routes are used. Grafana provisions a Prometheus
datasource and the **Home Energy Tracker - Overview** dashboard.

## Testing

Run tests for an individual module from the repository root, for example:

```powershell
mvn -f .\usage-service\pom.xml test
mvn -f .\api-gateway\pom.xml test
```

Some context or integration tests may require local infrastructure and
credentials. The repository has separate Maven projects rather than a root
multi-module build.

## Development notes

- Flyway migrations for the shared MySQL schema live in
  `user-service/src/main/resources/db/migration`. The other database-backed
  services have Hibernate schema generation disabled.
- Kafka clients running on the host connect to `localhost:9094`; containers
  on the Compose network use `kafka:9092`. InfluxDB uses the `homeenergy`
  organization and `usage-bucket` bucket.
- The scheduled threshold check can publish repeated alerts while a user
  remains over the threshold. InfluxDB is configured with one-week retention.
- The gateway's Swagger and actuator paths are excluded from authentication.
  The backend ports are accessible directly in this local setup, bypassing
  gateway authentication; do not treat this configuration as production
  security.
- Prometheus is configured for five days of retention, but its storage has no
  named volume in Compose. Removing its container can therefore lose metrics
  history.
- Stop the infrastructure with `docker compose down`. Avoid removing volumes
  or local data directories unless you intend to delete persisted data.
