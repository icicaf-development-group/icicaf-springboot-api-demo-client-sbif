package com.cencosud.cencopay.api_demo_client_sbif.client;

import com.cencosud.cencopay.api_demo_client_sbif.config.UfMetrics;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfDolarResponse;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfUfResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Timer;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cglib.core.Local;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;

import java.net.URI;

@Component
public class CmfSbifClient {

    // Jackson 2 (com.fasterxml) — CmfUfResponse usa @JsonProperty de Jackson 2.
    // Spring Boot 4 usa Jackson 3 (tools.jackson), por eso NO se inyecta el ObjectMapper del contexto.
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final RestClient restClient;
    private final UfMetrics ufMetrics;
    private final String baseUrl;
    private final String contextPath;
    private final String endPointUf;
    private final String endPointUsd;
    private final String apiKey;

    public CmfSbifClient(
            RestClient restClient,
            UfMetrics ufMetrics,
            @Value("${app-config.cmf.sbif.base-url}") String baseUrl,
            @Value("${app-config.cmf.sbif.context-path}") String contextPath,
            @Value("${app-config.cmf.sbif.end-point-uf}") String endPointUf,
            @Value("${app-config.cmf.sbif.end-point-usd}") String endPointUsd,
            @Value("${app-config.cmf.sbif.api-key}") String apiKey) {
        this.restClient = restClient;
        this.ufMetrics = ufMetrics;
        this.baseUrl = baseUrl;
        this.contextPath = contextPath;
        this.endPointUf = endPointUf;
        this.endPointUsd = endPointUsd;
        this.apiKey = apiKey;
    }

    public CmfUfResponse getUfToday() {
        var uri = UriComponentsBuilder.fromUriString(baseUrl + contextPath + endPointUf)
                .queryParam("apikey", apiKey)
                .queryParam("formato", "json")
                .build()
                .toUri();
        return executeRequest(uri);
    }

    public CmfUfResponse getUfDayToYear(String year, String month, String day) {
        var uri = UriComponentsBuilder.fromUriString(baseUrl + contextPath + endPointUf)
                .pathSegment(year, month, "dias", day)
                .queryParam("apikey", apiKey)
                .queryParam("formato", "json")
                .build()
                .toUri();
        return executeRequest(uri);
    }

    private CmfUfResponse executeRequest(URI uri) {
        ufMetrics.recordCall();
        Timer.Sample sample = ufMetrics.startTimer();
        try {
            var json = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);
            return OBJECT_MAPPER.readValue(json, CmfUfResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Error al parsear respuesta CMF", e);
        } finally {
            ufMetrics.stopTimer(sample);
        }
    }

    public CmfDolarResponse obtenerDolarhoy(){

        //Se define URI para obtener el valor del dolar para el dia, donde se definen los parametros necesarios.
        var uri = UriComponentsBuilder.fromUriString(baseUrl + contextPath + endPointUsd)
                .queryParam("apikey",apiKey)
                .queryParam("formato","JSON")
                .build()
                .toUri();


        var json = restClient.get()
                .uri(uri)
                .retrieve()
                .body(String.class);
        try {
            return OBJECT_MAPPER.readValue(json, CmfDolarResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Error al parsear respuesta CMF", e);
        }


    }

    public CmfDolarResponse obtenerDolarEspecif(String year, String month, String day) {

        int userYear = Integer.parseInt(year);
        int userMonth = Integer.parseInt(month);
        int userDay = Integer.parseInt(day);

        // Fecha ingresada por el usuario
        LocalDate userDate = LocalDate.of(userYear, userMonth, userDay);

        // Fecha actual
        LocalDate today = LocalDate.now();

        // Validación para Año
        if (userDate.isAfter(today)) {
            throw new IllegalArgumentException(
                    String.format("La fecha %s no es válida. Solo se puede consultar hasta %s", userDate, today)
            );
        }

        // Validacion para rango de Mes
        if (userMonth < 1 || userMonth >12){
            throw new IllegalArgumentException(
                    String.format("El mes ingresado debe estar entre 01 y 12. Dato ingresado: "+userMonth));
        }

        // 2. Construcción de URI
        var uri = UriComponentsBuilder.fromUriString(baseUrl + contextPath + endPointUsd)
                .pathSegment(year, month, "dias", day)
                .queryParam("apikey", apiKey)
                .queryParam("formato", "JSON")
                .build()
                .toUri();

        // 3. Llamada y mapeo
        try {
            var json = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);

            return OBJECT_MAPPER.readValue(json, CmfDolarResponse.class);

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error al parsear respuesta CMF", e);
        }
    }
}