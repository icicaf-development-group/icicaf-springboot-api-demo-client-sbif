# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Spring Boot 4.0.5 REST API client (Java 25, Gradle) that wraps the Chilean CMF/SBIF external API to expose the Unidad de Fomento (UF) exchange rate. Features Caffeine caching, OpenTelemetry tracing, Micrometer/Prometheus metrics, and Swagger UI docs.

## Common Commands

```bash
# Build & run
./gradlew build           # Full build including tests
./gradlew bootRun         # Run locally (use -Dspring.profiles.active=local)
./gradlew test            # Run all tests
./gradlew test --tests "com.cencosud.cencopay.api_demo_client_sbif.SomeTest"  # Single test

# Docker (observability stack)
docker-compose up -d      # Start Jaeger + OpenTelemetry Collector

# Load testing
k6 run k6/load-test.js
k6 run -e BASE_URL=<url> k6/load-test.js
```

## Environment Variables

Sensitive config is injected via environment variables (see `example-env.json` for the template, `local-env.json` for local use — gitignored):

- `CMF_SBIF_BASE_URL` — External CMF/SBIF API base URL
- `CMF_SBIF_API_KEY` — API key for CMF/SBIF

## Spring Profiles

| Profile | Port | Log Level | Trace Sampling | Notes |
|---------|------|-----------|----------------|-------|
| `local` | 8081 | DEBUG | 100% | All actuator endpoints exposed |
| `develop` | 8080 | INFO | 100% | |
| `qa` | 8080 | INFO | — | |
| `prod` | 8080 | WARN | 10% | Swagger disabled |

## Architecture

Server context path: `/api-demo-client-sbif`. Virtual threads enabled globally.

Request flow:

```
HTTP Request
  → TraceFilter              (extract W3C traceparent, create SERVER span, populate MDC)
  → UfController             (/api/uf/today, /api/uf/day-to-year)
  → UtmController            (/api/utm/today, /api/utm/year-and-month)
  → UfServiceImpl / UtmServiceImpl   (UF: caches getUfDayToYear; UTM: never cached)
  → CmfSbifClient            (RestClient with OTel context propagation to external API)
  → GlobalExceptionHandler   (ResourceAccessException→504, HttpClientError/ServerError→502,
                               ConstraintViolation→400, generic→500)
```

**Key packages** under `com.cencosud.cencopay.api_demo_client_sbif`:
- `controllers/` — `UfController`, `UtmController`
- `services/` + `services/impl/` — `UfService`/`UfServiceImpl`, `UtmService`/`UtmServiceImpl`
- `client/` — `CmfSbifClient` (uses Spring `RestClient`)
- `dto/` — `UfResponse`, `UtmResponse` (outbound); `CmfUfResponse`, `CmfUtmResponse` (from CMF API)
- `config/` — `CacheConfig`, `OpenTelemetryConfig`, `RestClientConfig`, `OpenApiConfig`, `UfMetrics`
- `exception/` — `GlobalExceptionHandler`
- `filter/` — `TraceFilter`

### Jackson 2 / Jackson 3 coexistence

Spring Boot 4 uses Jackson 3 (`tools.jackson`), but the CMF API DTOs (`CmfUfResponse`, `CmfUtmResponse`) use Jackson 2 annotations (`com.fasterxml.jackson.annotation.JsonProperty`) because the CMF JSON has PascalCase keys (`"UFs"`, `"Valor"`, `"Fecha"`). To handle this, `CmfSbifClient` deserializes responses using a static `new ObjectMapper()` (Jackson 2) rather than the Spring-managed `ObjectMapper` bean (Jackson 3).

## Caching

Caffeine cache named `uf`, configured in `CacheConfig`:
- Only `UfServiceImpl.getUfDayToYear(year, month, day)` is cached (key: `"{year}-{month}-{day}"`)
- TTL: 5 minutes, max 30 entries
- `getUfToday()` and all UTM methods are intentionally NOT cached

## Observability

- Traces: `OpenTelemetryConfig` → OTLP HTTP exporter (port 4318) → OTel Collector → Jaeger (UI at http://localhost:16686)
- `TraceFilter` injects `traceparent` (W3C) and `X-Trace-Id` headers into responses and populates MDC for log correlation
- Metrics: Micrometer/Prometheus at `/actuator/prometheus`; custom `cmf.api.calls` counter and `cmf.api.duration` timer defined in `UfMetrics` (tagged with `type=UF` or `type=UTM`)

## CI/CD

GitHub Actions workflow (`.github/workflows/deploy-develop-minikube.yml`) deploys to Minikube on push to `develop`. Runs on a self-hosted Windows runner using PowerShell. Deployment uses `k8s/deployment.yml` with variable substitution for image tag and namespace.

JSON property naming convention: `SNAKE_CASE` (configured globally in `application.yaml`).
