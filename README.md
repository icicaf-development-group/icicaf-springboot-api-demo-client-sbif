# API Demo Client SBIF — CencoPay

Cliente REST que consume la API de la Comisión para el Mercado Financiero (CMF/SBIF) para exponer el valor de la Unidad de Fomento (UF). Incluye caché con Caffeine, métricas con Micrometer/Prometheus, observabilidad con OpenTelemetry, documentación con Swagger y pruebas de carga con K6.

---

## Tabla de contenidos

1. [Stack tecnológico](#stack-tecnológico)
2. [Estructura del proyecto](#estructura-del-proyecto)
3. [Dependencias](#dependencias)
4. [Variables de entorno](#variables-de-entorno)
5. [Configuración por perfiles](#configuración-por-perfiles)
6. [Endpoints](#endpoints)
7. [DTOs](#dtos)
8. [Caché](#caché)
9. [Métricas](#métricas)
10. [Manejo de excepciones](#manejo-de-excepciones)
11. [Arquitectura de observabilidad](#arquitectura-de-observabilidad)
12. [Docker](#docker)
13. [Pruebas de carga K6](#pruebas-de-carga-k6)
14. [Pruebas unitarias](#pruebas-unitarias)
15. [Cómo correr el proyecto](#cómo-correr-el-proyecto)

---

## Stack tecnológico

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 25 | Lenguaje principal |
| Spring Boot | 4.0.5 | Framework base |
| Gradle | 9+ | Build tool |
| SpringDoc OpenAPI | 2.8.6 | Swagger UI / documentación |
| Caffeine | — | Caché en memoria |
| Micrometer + Prometheus | — | Métricas de la aplicación |
| OpenTelemetry | 1.44.0 | Trazas distribuidas |
| Jaeger | latest | Visualización de trazas |
| OpenTelemetry Collector | latest | Receptor y enrutador de trazas |
| K6 | — | Pruebas de carga |
| Docker | — | Contenerización multi-stage (Alpine) |

---

## Estructura del proyecto

```
api-demo-client-sbif/
├── src/
│   ├── main/
│   │   ├── java/com/cencosud/cencopay/api_demo_client_sbif/
│   │   │   ├── ApiDemoClientSbifApplication.java        # Entry point
│   │   │   ├── client/
│   │   │   │   └── CmfSbifClient.java                   # HTTP client hacia la API CMF/SBIF
│   │   │   ├── config/
│   │   │   │   ├── CacheConfig.java                     # Caffeine CacheManager (TTL 5 min, máx 30)
│   │   │   │   ├── OpenApiConfig.java                   # Swagger/OpenAPI metadata
│   │   │   │   ├── OpenTelemetryConfig.java             # SDK de trazas OTLP
│   │   │   │   ├── RestClientConfig.java                # HttpClient con propagación OTel
│   │   │   │   └── UfMetrics.java                       # Métricas Micrometer (Counter + Timer)
│   │   │   ├── controllers/
│   │   │   │   └── UfController.java                    # Endpoints REST de UF
│   │   │   ├── dto/
│   │   │   │   ├── CmfUfResponse.java                   # Record: respuesta cruda de la API CMF
│   │   │   │   └── UfResponse.java                      # Record: respuesta expuesta al cliente
│   │   │   ├── exception/
│   │   │   │   └── GlobalExceptionHandler.java          # @RestControllerAdvice (504, 500)
│   │   │   ├── filter/
│   │   │   │   └── TraceFilter.java                     # Filtro HTTP: inject/extract trace context
│   │   │   └── services/
│   │   │       ├── UfService.java                       # Interface del servicio
│   │   │       └── impl/
│   │   │           └── UfServiceImpl.java               # Implementación con @Cacheable
│   │   └── resources/
│   │       ├── application.yaml                         # Configuración base
│   │       ├── application-local.yaml                   # Perfil local (puerto 8081)
│   │       ├── application-dev.yaml                     # Perfil dev
│   │       ├── application-qa.yaml                      # Perfil qa
│   │       └── application-prod.yaml                    # Perfil producción
│   └── test/
│       ├── java/.../
│       │   ├── ApiDemoClientSbifApplicationTests.java       # Context load test
│       │   ├── client/CmfSbifClientTest.java                # Tests del HTTP client
│       │   ├── config/UfMetricsTest.java                    # Tests de métricas Micrometer
│       │   ├── controller/UfControllerTest.java             # Tests de endpoints REST (MockMvc)
│       │   └── services/UfServiceImplTest.java              # Tests del servicio
│       └── resources/application.yaml                       # Config de test (stubs)
├── docker/
│   └── otel-collector.yaml                              # Config del OTel Collector
├── k6/
│   └── load-test.js                                     # Script de pruebas de carga
├── Dockerfile                                           # Build multi-stage Alpine
├── docker-compose.yml                                   # Collector + Jaeger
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
| `spring-boot-starter-actuator` | implementation | Health, metrics, prometheus endpoints |
| `spring-boot-starter-cache` | implementation | Abstracción de caché (`@Cacheable`) |
| `springdoc-openapi-starter-webmvc-ui:2.8.6` | implementation | Swagger UI + OpenAPI 3.0 spec |
| `opentelemetry-bom:1.44.0` | platform | BOM para alinear versiones OTel |
| `opentelemetry-api` | implementation | API de trazas (Tracer, Span) |
| `opentelemetry-sdk` | implementation | SDK para configurar el TracerProvider |
| `opentelemetry-exporter-otlp` | implementation | Exportador OTLP HTTP → Collector |
| `micrometer-registry-prometheus` | implementation | Exposición de métricas en formato Prometheus |
| `caffeine` | implementation | Implementación de caché en memoria (Caffeine) |
| `spring-boot-devtools` | developmentOnly | Hot reload en desarrollo |
| `spring-boot-starter-webmvc-test` | testImplementation | MockMvc, tests de integración web |
| `junit-platform-launcher` | testRuntimeOnly | Runner de JUnit 5 |

---

## Variables de entorno

| Variable | Descripción | Requerida |
|---|---|---|
| `CMF_SBIF_BASE_URL` | URL base de la API CMF/SBIF | Si |
| `CMF_SBIF_API_KEY` | API Key para autenticación CMF/SBIF | Si |
| `SPRING_PROFILES_ACTIVE` | Perfil activo (`local`, `dev`, `qa`, `prod`) | No (default: `local`) |
| `OTEL_EXPORTER_OTLP_ENDPOINT` | Endpoint OTLP para exportar trazas | Solo en `prod` |

---

## Configuración por perfiles

El perfil activo por defecto es `local`. Se cambia con la variable de entorno `SPRING_PROFILES_ACTIVE`.

### Comparativa de perfiles

| Parámetro | local | dev | qa | prod |
|---|---|---|---|---|
| Puerto | **8081** | 8080 | 8080 | 8080 |
| Log level | DEBUG | DEBUG | INFO | WARN |
| Health details | always | always | — | — |
| Swagger UI | habilitado | habilitado | habilitado | **deshabilitado** |
| Tracing sampling | 100% | — | — | 10% |
| OTel endpoint | `localhost:4318` | — | — | `${OTEL_EXPORTER_OTLP_ENDPOINT}` |
| ANSI colors | siempre | siempre | siempre | **nunca** |
| Actuator endpoints | health, info, caches, metrics, prometheus | health | — | — |

### Configuración base (`application.yaml`)

| Propiedad | Valor | Descripción |
|---|---|---|
| `spring.application.name` | `api-demo-client-sbif` | Nombre del servicio |
| `server.servlet.context-path` | `/api-demo-client-sbif` | Prefijo de todos los endpoints |
| `spring.threads.virtual.enabled` | `true` | Virtual threads activos globalmente |
| `spring.jackson.property-naming-strategy` | `SNAKE_CASE` | Serialización JSON en snake_case |
| `spring.cache.type` | `caffeine` | Motor de caché |
| `springdoc.swagger-ui.path` | `/swagger-ui.html` | URL del Swagger UI |
| `springdoc.swagger-ui.try-it-out-enabled` | `true` | Permite ejecutar requests desde el UI |
| `springdoc.swagger-ui.display-request-duration` | `true` | Muestra duración de requests en Swagger |
| `springdoc.api-docs.path` | `/api-docs` | URL del JSON spec OpenAPI |
| `rest-client.connect-timeout` | `5s` | Timeout de conexión del RestClient |
| `rest-client.read-timeout` | `10s` | Timeout de lectura del RestClient |
| `management.endpoints.web.exposure.include` | `health` | Endpoints de actuator expuestos (base) |
| `app-config.cmf.sbif.context-path` | `/api-sbifv3/recursos_api` | Context path de la API CMF |
| `app-config.cmf.sbif.end-point-uf` | `/uf` | Endpoint UF de la API CMF |

---

## Endpoints

**Base URL:** `http://localhost:8081/api-demo-client-sbif`

| Método | Path | Descripción | Params | Respuesta exitosa | Cache |
|---|---|---|---|---|---|
| `GET` | `/api/uf/today` | Valor UF del día actual | — | `200 UfResponse` | No |
| `GET` | `/api/uf/day-to-year` | Valor UF de una fecha específica | `year`, `month`, `day` | `200 UfResponse` | Si (5 min) |
| `GET` | `/actuator/health` | Estado del servicio | — | `200 {"status":"UP"}` | — |
| `GET` | `/actuator/metrics` | Métricas (solo en `local`) | — | JSON Micrometer | — |
| `GET` | `/actuator/prometheus` | Métricas en formato Prometheus (solo en `local`) | — | texto Prometheus | — |
| `GET` | `/swagger-ui.html` | Documentación interactiva | — | UI Swagger | — |
| `GET` | `/api-docs` | Spec OpenAPI 3.0 en JSON | — | OpenAPI JSON | — |

### Query params de `/api/uf/day-to-year`

| Parámetro | Tipo | Ejemplo | Descripción |
|---|---|---|---|
| `year` | `String` | `2025` | Año de consulta |
| `month` | `String` | `03` | Mes de consulta |
| `day` | `String` | `15` | Día de consulta |

---

## DTOs

### `UfResponse` (respuesta expuesta al cliente)

| Campo | Tipo | Descripción |
|---|---|---|
| `valor` | `String` | Valor de la UF del día consultado |
| `fecha` | `String` | Fecha correspondiente al valor |

### `CmfUfResponse` (respuesta cruda de la API CMF)

| Campo | Tipo | Descripción |
|---|---|---|
| `UFs` | `List<UfValue>` | Lista de valores UF retornados por CMF |

#### `CmfUfResponse.UfValue`

| Campo JSON | Tipo | Descripción |
|---|---|---|
| `Valor` | `String` | Valor de la UF |
| `Fecha` | `String` | Fecha del valor |

### Flujo de transformación

```
CMF API → CmfUfResponse → UfServiceImpl → UfResponse → cliente
```

---

## Caché

Configurado en `CacheConfig.java` con Caffeine:

| Parámetro | Valor | Descripción |
|---|---|---|
| Cache name | `uf` | Nombre del caché |
| TTL | 5 minutos | Tiempo de vida tras escritura |
| Tamaño máximo | 30 entradas | Límite de entradas en memoria |
| Cache manager | `ufCacheManager` | Bean referenciado en `@Cacheable` |

Solo se cachea `getUfDayToYear` — la clave es `"{year}-{month}-{day}"`. `getUfToday` no se cachea dado que siempre retorna el valor actual.

```java
@Cacheable(value = "uf", key = "#year + '-' + #month + '-' + #day", cacheManager = "ufCacheManager")
public UfResponse getUfDayToYear(String year, String month, String day) { ... }
```

---

## Métricas

### Métricas automáticas (Micrometer + Actuator)

Spring Boot Actuator registra automáticamente métricas HTTP client/server cuando `micrometer-registry-prometheus` está en el classpath.

| Métrica | Tipo | Descripción |
|---|---|---|
| `http.server.requests` | Timer | Duración de requests entrantes al servidor |
| `http.client.requests` | Timer | Duración de llamadas salientes (RestClient → CMF) |
| `jvm.*` | Varios | Métricas de JVM (heap, GC, threads) |

### Métricas personalizadas (`UfMetrics.java`)

| Métrica | Tipo | Descripción |
|---|---|---|
| `uf.api.calls` | Counter | Llamadas totales realizadas a la API CMF UF |
| `uf.api.duration` | Timer | Tiempo de respuesta de la API CMF UF |

Acceso local (perfil `local`):
- Todas las métricas: `http://localhost:8081/api-demo-client-sbif/actuator/metrics`
- Formato Prometheus: `http://localhost:8081/api-demo-client-sbif/actuator/prometheus`

---

## Manejo de excepciones

`GlobalExceptionHandler` captura excepciones a nivel global con `@RestControllerAdvice`:

| Excepción | Código HTTP | Error | Descripción |
|---|---|---|---|
| `ResourceAccessException` | `504 Gateway Timeout` | `Gateway Timeout` | El servicio externo (CMF) no respondió a tiempo |
| `Exception` (genérica) | `500 Internal Server Error` | `Internal Server Error` | Error inesperado del servidor |

### Estructura de la respuesta de error

```json
{
  "timestamp": "2026-04-04T12:00:00Z",
  "status": 504,
  "error": "Gateway Timeout",
  "message": "El servicio externo no respondió a tiempo",
  "path": "/api-demo-client-sbif/api/uf/today"
}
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
docker build -t api-demo-client-sbif .
docker run -p 8081:8080 \
  -e SPRING_PROFILES_ACTIVE=local \
  -e CMF_SBIF_BASE_URL=https://api.cmfchile.cl \
  -e CMF_SBIF_API_KEY=tu_api_key \
  api-demo-client-sbif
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
k6 run -e BASE_URL=http://mi-servidor:8080/api-demo-client-sbif k6/load-test.js
```

---

## Pruebas unitarias

### Stack de testing

| Herramienta | Rol |
|---|---|
| JUnit Jupiter | Ejecutar los tests (`@Test`, `@ExtendWith`) |
| Mockito | Crear mocks (`@Mock`, `@InjectMocks`, `@MockitoBean`) |
| MockMvc | Simular requests HTTP al controlador sin levantar servidor |
| JaCoCo | Medir cobertura de código y generar reportes |

> JUnit Jupiter y Mockito vienen incluidos transitivamente en `spring-boot-starter-webmvc-test`.

### Cobertura actual

**85.7% de instrucciones** (objetivo mínimo: 80%)

| Clase | Cobertura |
|---|---|
| `UfController` | 100% |
| `UfServiceImpl` | 100% |
| `CmfSbifClient` | 100% |
| `GlobalExceptionHandler` | 100% |
| `UfMetrics` | 100% |
| `CacheConfig` | 100% |
| `OpenApiConfig` | 100% |
| `TraceFilter` | 86% |
| `OpenTelemetryConfig` | — (mockeado para evitar conflicto con `buildAndRegisterGlobal()`) |

### Tests por clase

| Clase de test | Tipo | Qué cubre |
|---|---|---|
| `UfControllerTest` | `@WebMvcTest` | Endpoints GET, respuestas 200/504/500, params faltantes |
| `UfServiceImplTest` | Unitario (Mockito) | Mapeo `CmfUfResponse → UfResponse`, selección del primer elemento |
| `CmfSbifClientTest` | Unitario (Mockito) | Construcción de URI, parseo de JSON, error de parseo |
| `UfMetricsTest` | Unitario | Registro de métricas, incremento de counter, inicio de timer |
| `ApiDemoClientSbifApplicationTests` | `@SpringBootTest` | Carga del contexto de Spring |

### Correr los tests

```bash
# Ejecutar todos los tests
./gradlew test

# Ejecutar un test específico
./gradlew test --tests "com.cencosud.cencopay.api_demo_client_sbif.controller.UfControllerTest"

# Verificar que se cumple el umbral del 80%
./gradlew test jacocoTestCoverageVerification
```

### Reporte de cobertura

Tras ejecutar `./gradlew test` se generan automáticamente los reportes en:

| Formato | Ruta |
|---|---|
| HTML (navegador) | `build/reports/jacoco/test/html/index.html` |
| XML (CI/CD) | `build/reports/jacoco/test/jacocoTestReport.xml` |

---

## Cómo correr el proyecto

### Requisitos

- Java 25
- Gradle 9+ (o usar `./gradlew`)
- Docker (para la infraestructura de observabilidad)
- API Key de CMF/SBIF

### Pasos

```bash
# 1. Exportar variables de entorno requeridas
export CMF_SBIF_BASE_URL=https://api.cmfchile.cl
export CMF_SBIF_API_KEY=tu_api_key

# 2. Levantar Jaeger + OTel Collector
docker compose up -d

# 3. Correr la aplicación en perfil local (puerto 8081)
./gradlew bootRun

# 4. Acceder a Swagger UI
# http://localhost:8081/api-demo-client-sbif/swagger-ui.html

# 5. Ver trazas en Jaeger
# http://localhost:16686

# 6. Correr pruebas unitarias
./gradlew test
```

### Ejemplos de request

**Obtener UF del día actual:**
```bash
curl http://localhost:8081/api-demo-client-sbif/api/uf/today
```

**Obtener UF de una fecha específica:**
```bash
curl "http://localhost:8081/api-demo-client-sbif/api/uf/day-to-year?year=2025&month=03&day=15"
```

### Respuesta esperada

```json
{
  "valor": "38500.50",
  "fecha": "2026-04-04"
}
```

---

## Contacto

**ICICAF Team** — admin@icicaf.cl