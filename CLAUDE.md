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

Request flow:

```
HTTP Request
  → TraceFilter          (extract W3C traceparent, create SERVER span, populate MDC)
  → UfController         (/api/uf/today, /api/uf/day-to-year)
  → UfServiceImpl        (checks Caffeine cache on getUfDayToYear; getUfToday is never cached)
  → CmfSbifClient        (RestClient with OTel context propagation to external API)
  → GlobalExceptionHandler (ResourceAccessException→504, generic→500)
```

**Key packages** under `com.cencosud.cencopay.api_demo_client_sbif`:
- `controllers/` — `UfController`
- `services/` + `services/impl/` — `UfService` interface + `UfServiceImpl`
- `client/` — `CmfSbifClient` (uses Spring `RestClient`)
- `dto/` — `UfResponse` (outbound), `CmfUfResponse` (from external API)
- `config/` — `CacheConfig`, `OpenTelemetryConfig`, `RestClientConfig`, `OpenApiConfig`, `UfMetrics`
- `exception/` — `GlobalExceptionHandler`
- `filter/` — `TraceFilter`

## Caching

Caffeine cache named `uf`, configured in `CacheConfig`:
- Only `getUfDayToYear(year, month, day)` is cached (key: `"{year}-{month}-{day}"`)
- TTL: 5 minutes, max 30 entries
- `getUfToday()` is intentionally NOT cached

## Observability

- Traces: `OpenTelemetryConfig` → OTLP HTTP exporter (port 4318) → OTel Collector → Jaeger (UI at http://localhost:16686)
- `TraceFilter` injects `traceparent` (W3C) and `X-Trace-Id` headers into responses and populates MDC for log correlation
- Metrics: Micrometer/Prometheus at `/actuator/prometheus`; custom `uf.api.calls` counter and `uf.api.duration` timer defined in `UfMetrics`

## CI/CD

GitHub Actions workflow (`.github/workflows/deploy-develop-minikube.yml`) deploys to Minikube on push to `develop`. Runs on a self-hosted Windows runner using PowerShell. Deployment uses `k8s/deployment.yml` with variable substitution for image tag and namespace.

JSON property naming convention: `SNAKE_CASE` (configured globally in `application.yaml`).
