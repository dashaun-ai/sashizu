# Sashizu

Sashizu (指図, “directions” or “instructions”) is the central configuration service for the
Kansei platform. It serves versioned configuration from
[`dashaun-ai/okite`](https://github.com/dashaun-ai/okite) and broadcasts refresh instructions over
the platform RabbitMQ instance with Spring Cloud Config Bus.

## Stack

- Java 25 (SDKMAN pin: `25.0.3-librca`)
- Spring Boot 4.2.x
- Spring Cloud 2026.0.x
- Spring Cloud Config Server with a Git backend
- Spring Cloud Config Monitor and Bus over RabbitMQ
- OTLP logs, metrics, and traces to Grafana LGTM
- Spring Boot Docker Compose support for local development

## Run locally

Docker Compose starts RabbitMQ and Grafana LGTM automatically when the application starts. If those
ports are already owned by the iteration02 platform stack, reuse that stack instead:

```bash
export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.3-librca
SASHIZU_DOCKER_COMPOSE_ENABLED=false ./mvnw spring-boot:run
```

Otherwise a standalone run is simply:

```bash
export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.3-librca
./mvnw spring-boot:run
```

Sashizu listens on `http://localhost:8888`. RabbitMQ management is on
`http://localhost:15672` (`kansei` / `kansei`) and Grafana is on `http://localhost:3000`.

Verify that Kansei configuration is available:

```bash
curl http://localhost:8888/kansei/default
```

## Live refresh flow

Clients need both Config Client and Config Bus AMQP:

```xml
<dependency>
  <groupId>org.springframework.cloud</groupId>
  <artifactId>spring-cloud-starter-config</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.cloud</groupId>
  <artifactId>spring-cloud-starter-bus-amqp</artifactId>
</dependency>
```

They import Sashizu during startup:

```yaml
spring:
  config:
    import: configserver:${SASHIZU_URL:http://localhost:8888}
```

After committing configuration to Okite, either POST `/actuator/busrefresh` on Sashizu or configure
a GitHub push webhook to POST to Sashizu's `/monitor` endpoint. Config Monitor identifies affected
applications and publishes targeted refresh events. Sashizu and every refreshable client must share
the same RabbitMQ broker and include Config Bus AMQP.

Configuration binding still matters: `@ConfigurationProperties` beans are rebound and
`@RefreshScope` beans are recreated. Values captured by ordinary singleton construction do not become
refreshable merely because the bus is present.

Protect `/monitor` and `/actuator/busrefresh` at the route or application security layer before
exposing Sashizu publicly. The default project deliberately does not invent a platform identity or
secret contract.

Sashizu itself is intentionally not a Config Client. Its Git URI, RabbitMQ binding, OTLP endpoints,
and Docker Compose switch are bootstrap configuration: asking the configuration server to configure
itself would create a circular startup dependency.

## Configuration

| Environment variable | Default | Purpose |
|---|---|---|
| `SASHIZU_GIT_URI` | `https://github.com/dashaun-ai/okite.git` | Configuration repository |
| `SASHIZU_GIT_DEFAULT_LABEL` | `main` | Git branch |
| `SASHIZU_RABBITMQ_HOST` | `localhost` | Shared RabbitMQ host |
| `SASHIZU_RABBITMQ_PORT` | `5672` | Shared RabbitMQ port |
| `SASHIZU_RABBITMQ_USER` | `kansei` | RabbitMQ user |
| `SASHIZU_RABBITMQ_PASSWORD` | `kansei` | RabbitMQ password (override outside local development) |
| `OTEL_EXPORTER_OTLP_TRACES_ENDPOINT` | `http://localhost:4318/v1/traces` | LGTM traces |
| `OTEL_EXPORTER_OTLP_METRICS_ENDPOINT` | `http://localhost:4318/v1/metrics` | LGTM metrics |
| `OTEL_EXPORTER_OTLP_LOGS_ENDPOINT` | `http://localhost:4318/v1/logs` | LGTM logs |

## Build

```bash
export JAVA_HOME=$HOME/.sdkman/candidates/java/25.0.3-librca
./mvnw verify
```

## Release and deployment

A merge to `main` is all it takes. Advisor Promote tests the commit and pushes the next tag, `release.yml` builds,
signs, and publishes the JAR to the private Nexus, and `deploy.yml` deploys that JAR to `dashaun-ai` / `prod` on tetsube.
A failed health check rolls the app back. Redeploy a release with `gh workflow run deploy -f tag=v1.2.3`.

The app has only the internal route `sashizu.apps.internal`, because `/monitor` and `/actuator/busrefresh` have no
login. Every app that reads its configuration from here needs a network policy to Sashizu on port 8080.
