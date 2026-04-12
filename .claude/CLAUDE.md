# ICICAF SPRINGBOOT API DEMO CLIENT SBIF — Project Context

## Stack
- Java 25, lenguaje principal
- Framework, SpringBoot v4.0.5
- API REST, 
- OpenaApi 3, Swagger para documentación
- Gradle 9.4.1 Build tool
- Output: JSON estructurado, SNAKE_CASE

## Convenciones de código
- Logs estructurados (nivel: info/warn/error)
- Variables de entorno en XXXX-env.json (nunca hardcodear API keys ni secretos)
- Tests, cobertura mínima 80%
- RestClient (Spring 6+) — NO usar RestTemplate ni WebClient
- Manejo de errores: siempre retornar ProblemDetail (RFC 7807)
- Logs: SLF4J con MDC para traceId
- Tests: JUnit 5 + Mockito + @SpringBootTest para integration tests

## Formato de respuesta JSON (SNAKE_CASE)
{
"indicator_code": "UF",
"value": 38500.50,
"value_formatted": "$38.500,50",
"currency": "CLP",
"date": "2026-04-10",
"source": "CMF_OFFICIAL",
"fetched_at": "2026-04-10T14:30:00Z"
}

## Estructura del proyecto
- Mantener patrones de diseño
- Optimización del código

## Errores conocidos CMF API
- Valor viene como String "38.500,50" → parsear con NumberFormat es-CL
- A veces retorna XML aunque se pida JSON → validar Content-Type
- Rate limit no documentado → implementar circuit breaker (Resilience4j)
