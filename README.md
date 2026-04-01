# API Template Demo — CencoPay

Template base de API REST para el equipo de migración de CencoPay. Incluye observabilidad con OpenTelemetry, documentación con Swagger, pruebas de carga con K6 y contenerización con Docker multi-stage.

---

## Tabla de contenidos

1. [Stack tecnológico](#stack-tecnológico)
2. [Estructura del proyecto](#estructura-del-proyecto)
3. [Dependencias](#dependencias)
4. [Configuración por perfiles](#configuración-por-perfiles)
5. [Endpoints](#endpoints)
6. [DTOs](#dtos)
7. [Arquitectura de observabilidad](#arquitectura-de-observabilidad)
8. [Docker](#docker)
9. [Pruebas de carga K6](#pruebas-de-carga-k6)
10. [Cómo correr el proyecto](#cómo-correr-el-proyecto)

---

## Stack tecnológico

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 25 | Lenguaje principal |
| Spring Boot | 4.0.5 | Framework base |
| Gradle | 9.4.1 | Build tool |
| SpringDoc OpenAPI | 2.8.6 | Swagger UI / documentación |
| OpenTelemetry | 1.44.0 | Trazas distribuidas |
| Jaeger | latest | Visualización de trazas |
| OpenTelemetry Collector | latest | Receptor y enrutador de trazas |
| K6 | — | Pruebas de carga |
| Docker | — | Contenerización multi-stage (Alpine) |

---

## Estructura del proyecto

```
api-template-demo/
├── src/
│   ├── main/
│   │   ├── java/com/cencosud/cencopay/api_template_demo/
│   │   │   ├── ApiTemplateDemoApplication.java       # Entry point
│   │   │   ├── config/
│   │   │   │   ├── OpenApiConfig.java                # Swagger/OpenAPI metadata
│   │   │   │   ├── OpenTelemetryConfig.java          # SDK de trazas OTLP
│   │   │   │   └── RestClientConfig.java             # HttpClient con propagación OTel
│   │   │   ├── controllers/
│   │   │   │   └── ApiTemplateDemoController.java    # Endpoints REST
│   │   │   ├── dto/
│   │   │   │   ├── CardType.java                     # Enum: Debit, Credit, CAT, Prepaid
│   │   │   │   ├── HelloErrorResponse.java           # Record: respuesta de error
│   │   │   │   ├── HelloOkResponse.java              # Record: respuesta exitosa
│   │   │   │   ├── HelloResponse.java                # Sealed interface (Ok | Error)
│   │   │   │   └── HelloTransactionRequest.java      # Record: body del request
│   │   │   ├── filter/
│   │   │   │   └── TraceFilter.java                  # Filtro HTTP: inject/extract trace
│   │   │   └── services/
│   │   │       ├── HelloService.java                 # Interface del servicio
│   │   │       └── impl/
│   │   │           └── HelloServiceImpl.java         # Implementación del servicio
│   │   └── resources/
│   │       ├── application.yaml                      # Configuración base
│   │       ├── application-local.yaml                # Perfil local
│   │       ├── application-dev.yaml                  # Perfil dev
│   │       ├── application-qa.yaml                   # Perfil qa
│   │       ├── application-prod.yaml                 # Perfil producción
│   │       └── banner.txt                            # Banner de inicio
│   └── test/
│       └── java/.../ApiTemplateDemoApplicationTests.java
├── docker/
│   └── otel-collector.yaml                           # Config del OTel Collector
├── k6/
│   └── load-test.js                                  # Script de pruebas de carga
├── Dockerfile                                        # Build multi-stage Alpine
├── docker-compose.yml                                # Collector + Jaeger
├── build.gradle
└── settings.gradle
```

---

## Dependencias

Definidas en `build.gradle`:

| Dependencia | Scope | Propósito |
|---|---|---|
| `spring-boot-starter-webmvc` | implementation | MVC, DispatcherServlet, REST controllers |
| `spring-boot-starter-validation` | implementation | `@Valid`, Jakarta Bean Validation |
| `spring-boot-starter-actuator` | implementation | Health check en `/actuator/health` |
| `springdoc-openapi-starter-webmvc-ui:2.8.6` | implementation | Swagger UI + OpenAPI 3.0 spec |
| `opentelemetry-bom:1.44.0` | platform | BOM para alinear versiones OTel |
| `opentelemetry-api` | implementation | API de trazas (Tracer, Span) |
| `opentelemetry-sdk` | implementation | SDK para configurar el TracerProvider |
| `opentelemetry-exporter-otlp` | implementation | Exportador OTLP HTTP → Collector |
| `spring-boot-devtools` | developmentOnly | Hot reload en desarrollo |
| `spring-boot-starter-webmvc-test` | testImplementation | MockMvc, tests de integración web |
| `junit-platform-launcher` | testRuntimeOnly | Runner de JUnit 5 |

---

## Configuración por perfiles

El perfil activo por defecto es `local`. Se cambia con la variable de entorno `SPRING_PROFILES_ACTIVE`.

### Comparativa de perfiles

| Parámetro | local | dev | qa | prod |
|---|---|---|---|---|
| Puerto | 8080 | 8080 | 8080 | 8080 |
| DB URL | `localhost:5432/postgres` | `localhost:5432/cencopay_dev` | `qa-db-server:5432/cencopay_qa` | Variable de entorno |
| DB Usuario | `postgres` | `dev_user` | `qa_user` | `${DB_USERNAME}` |
| Log level | DEBUG | DEBUG | INFO | WARN |
| Health details | always | always | — | — |
| Swagger UI | habilitado | habilitado | habilitado | **deshabilitado** |
| Tracing sampling | 100% | — | — | 10% |
| OTel endpoint | `localhost:4318` | — | — | `${OTEL_EXPORTER_OTLP_ENDPOINT}` |
| ANSI colors | siempre | siempre | siempre | **nunca** |

### Configuración base (`application.yaml`)

| Propiedad | Valor | Descripción |
|---|---|---|
| `spring.application.name` | `api-template-demo` | Nombre del servicio (también en OTel `service.name`) |
| `server.servlet.context-path` | `/api-template-demo` | Prefijo de todos los endpoints |
| `spring.threads.virtual.enabled` | `true` | Virtual threads activos globalmente |
| `spring.jackson.property-naming-strategy` | `SNAKE_CASE` | Serialización JSON en snake_case |
| `springdoc.swagger-ui.path` | `/swagger-ui.html` | URL del Swagger UI |
| `springdoc.api-docs.path` | `/api-docs` | URL del JSON spec OpenAPI |
| `rest-client.connect-timeout` | `5s` | Timeout de conexión del RestClient |
| `rest-client.read-timeout` | `10s` | Timeout de lectura del RestClient |
| `management.endpoints.web.exposure.include` | `health` | Solo expone el endpoint de salud |

---

## Endpoints

**Base URL:** `http://localhost:8080/api-template-demo`

| Método | Path | Descripción | Body | Respuesta exitosa | Respuesta error |
|---|---|---|---|---|---|
| `POST` | `/api/hello-transaction/{transactionId}` | Procesa una transacción | `HelloTransactionRequest` | `200 HelloOkResponse` | `500 HelloErrorResponse` |
| `GET` | `/actuator/health` | Estado del servicio | — | `200 {"status":"UP"}` | — |
| `GET` | `/swagger-ui.html` | Documentación interactiva | — | UI Swagger | — |
| `GET` | `/api-docs` | Spec OpenAPI 3.0 en JSON | — | OpenAPI JSON | — |

### Path variable `{transactionId}`

| Parámetro | Tipo | Descripción |
|---|---|---|
| `transactionId` | `UUID` | Identificador único de la transacción |

---

## DTOs

### `HelloTransactionRequest` (body del POST)

| Campo | Tipo | Validación | Ejemplo |
|---|---|---|---|
| `card_id` | `UUID` | `@NotNull` | `550e8400-e29b-41d4-a716-446655440000` |
| `card_type` | `CardType` | `@NotNull` | `Credit` |
| `amount` | `BigDecimal` | `@NotNull @Positive` | `150.00` |
| `installments` | `int` | `@Min(1)` | `3` |
| `timestamp` | `Instant` | `@NotNull` | `2026-04-01T12:00:00Z` |

### `CardType` (enum)

| Valor | Descripción |
|---|---|
| `Debit` | Tarjeta de débito |
| `Credit` | Tarjeta de crédito |
| `CAT` | Tarjeta CAT |
| `Prepaid` | Tarjeta prepagada |

### `HelloOkResponse` (respuesta 200)

| Campo | Tipo | Descripción |
|---|---|---|
| `mensaje` | `String` | Descripción de la transacción procesada |
| `estado` | `String` | Siempre `"ok"` |

### `HelloErrorResponse` (respuesta 500)

| Campo | Tipo | Descripción |
|---|---|---|
| `mensaje` | `String` | Descripción del error |
| `codigo` | `int` | Código de error interno |

### Jerarquía sealed interface

```
HelloResponse (sealed interface)
├── HelloOkResponse   (record, implementa HelloResponse)
└── HelloErrorResponse (record, implementa HelloResponse)
```

El controller usa **pattern matching** en un `switch` para garantizar exhaustividad en tiempo de compilación:

```java
return switch (response) {
    case HelloOkResponse ok     -> ResponseEntity.ok(ok);
    case HelloErrorResponse err -> ResponseEntity.internalServerError().body(err);
};
```

---

## Arquitectura de observabilidad

```
[ Spring Boot App ]
        │  OTLP HTTP (puerto 4318)
        ▼
[ OTel Collector ]
        │  OTLP gRPC (puerto 4317)
        ▼
    [ Jaeger ]
        │  UI (puerto 16686)
        ▼
  [ Navegador ]
```

### Componentes

| Componente | Clase | Responsabilidad |
|---|---|---|
| `OpenTelemetryConfig` | `@Configuration` | Construye el `OpenTelemetrySdk` con `OtlpHttpSpanExporter` y `W3CTraceContextPropagator` |
| `TraceFilter` | `OncePerRequestFilter` | Extrae contexto del request HTTP, crea span `SERVER`, inyecta `traceparent` y `X-Trace-Id` en la respuesta, llena el MDC |
| `RestClientConfig` | `@Configuration` | Crea un `RestClient` con `JdkClientHttpRequestFactory` y propagación automática de contexto OTel en cada request saliente |
| Controller | `ApiTemplateDemoController` | Anota el span actual con el `transaction.id` como atributo |

### Headers de traza en la respuesta

| Header | Formato | Ejemplo |
|---|---|---|
| `traceparent` | W3C Trace Context (`00-{traceId}-{spanId}-{flags}`) | `00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01` |
| `X-Trace-Id` | Alias del traceId | `4bf92f3577b34da6a3ce929d0e0e4736` |

### Configuración del OTel Collector (`docker/otel-collector.yaml`)

| Sección | Valor | Descripción |
|---|---|---|
| Receiver | `otlp/http:0.0.0.0:4318` | Recibe trazas desde la app |
| Exporter | `otlp/grpc → jaeger:4317` | Reenvía trazas a Jaeger |
| Pipeline | `traces: [otlp] → [otlp/jaeger]` | Pipeline de trazas |

---

## Docker

### Dockerfile (multi-stage)

| Stage | Imagen base | Propósito |
|---|---|---|
| `builder` | `eclipse-temurin:25-jdk-alpine` | Compila el proyecto y genera el JAR con `./gradlew bootJar` |
| Final | `eclipse-temurin:25-jre-alpine` | Imagen liviana que solo copia el JAR y lo ejecuta |

### docker-compose.yml

| Servicio | Imagen | Puerto host | Puerto contenedor | Descripción |
|---|---|---|---|---|
| `otel-collector` | `otel/opentelemetry-collector-contrib:latest` | 4318 | 4318 | Recibe trazas OTLP HTTP desde la app |
| `jaeger` | `jaegertracing/all-in-one:latest` | 16686 | 16686 | UI de visualización de trazas |
| `jaeger` | `jaegertracing/all-in-one:latest` | 4317 | 4317 | Recibe trazas OTLP gRPC desde el collector |

### Levantar la infraestructura de observabilidad

```bash
docker compose up -d
```

Luego acceder a la UI de Jaeger en: `http://localhost:16686`

### Construir y correr la app como contenedor

```bash
docker build -t api-template-demo .
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=local \
  api-template-demo
```

---

## Pruebas de carga K6

Script ubicado en `k6/load-test.js`.

### Etapas de carga

| Etapa | Duración | Usuarios virtuales | Descripción |
|---|---|---|---|
| Ramp up | 15s | 0 → 100 | Crecimiento gradual inicial |
| Soak | 30s | 100 → 1000 | Escalado a carga máxima |
| Hold | 30s | 1000 | Carga sostenida |
| Ramp down | 15s | 1000 → 0 | Descarga gradual |

### Umbrales (thresholds)

| Métrica | Umbral | Descripción |
|---|---|---|
| `http_req_duration` | `p(95) < 500ms` | El 95% de los requests debe responder en menos de 500ms |
| `http_req_failed` | `rate < 1%` | Menos del 1% de requests puede fallar |

### Checks por request

| Check | Condición |
|---|---|
| Status HTTP | `status === 200` |
| Tiempo de respuesta | `timings.duration < 500ms` |
| Body válido | `JSON.parse(body).mensaje !== undefined` |

### Correr las pruebas

```bash
# Contra ambiente local (por defecto)
k6 run k6/load-test.js

# Contra otro ambiente
k6 run -e BASE_URL=http://mi-servidor:8080/api-template-demo k6/load-test.js
```

---

## Cómo correr el proyecto

### Requisitos

- Java 25
- Gradle 9+ (o usar `./gradlew`)
- Docker (para la infraestructura de observabilidad)

### Pasos

```bash
# 1. Levantar Jaeger + OTel Collector
docker compose up -d

# 2. Correr la aplicación en perfil local
./gradlew bootRun

# 3. Acceder a Swagger UI
# http://localhost:8080/api-template-demo/swagger-ui.html

# 4. Ver trazas en Jaeger
# http://localhost:16686

# 5. Correr pruebas unitarias
./gradlew test
```

### Ejemplo de request

```bash
curl -X POST http://localhost:8080/api-template-demo/api/hello-transaction/550e8400-e29b-41d4-a716-446655440000 \
  -H "Content-Type: application/json" \
  -d '{
    "card_id": "550e8400-e29b-41d4-a716-446655440000",
    "card_type": "Credit",
    "amount": 150.00,
    "installments": 3,
    "timestamp": "2026-04-01T12:00:00Z"
  }'
```

### Respuesta esperada

```json
{
  "mensaje": "Transacción [550e8400-e29b-41d4-a716-446655440000] recibida para tarjeta 550e8400-e29b-41d4-a716-446655440000 (Credit) por 150.00 en 3 cuotas",
  "estado": "ok"
}
```

---

## Contacto

**CencoPay Migration Team** — cencopay@cencosud.com
