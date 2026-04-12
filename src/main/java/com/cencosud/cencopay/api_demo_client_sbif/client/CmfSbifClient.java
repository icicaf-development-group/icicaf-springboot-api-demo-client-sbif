package com.cencosud.cencopay.api_demo_client_sbif.client;

import com.cencosud.cencopay.api_demo_client_sbif.config.UfMetrics;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfDolarResponse;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfUfResponse;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfUtmResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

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
    private final String endPointUtm;
    private final String endPointUsd;
    private final String apiKey;

    public CmfSbifClient(
            RestClient restClient,
            UfMetrics ufMetrics,
            @Value("${app-config.cmf.sbif.base-url}") String baseUrl,
            @Value("${app-config.cmf.sbif.context-path}") String contextPath,
            @Value("${app-config.cmf.sbif.end-point-uf}") String endPointUf,
            @Value("${app-config.cmf.sbif.end-point-utm}") String endPointUtm,
            @Value("${app-config.cmf.sbif.end-point-usd}") String endPointUsd,
            @Value("${app-config.cmf.sbif.api-key}") String apiKey) {
        this.restClient = restClient;
        this.ufMetrics = ufMetrics;
        this.baseUrl = baseUrl;
        this.contextPath = contextPath;
        this.endPointUf = endPointUf;
        this.endPointUtm = endPointUtm;
        this.endPointUsd = endPointUsd;
        this.apiKey = apiKey;
    }

    public CmfUfResponse getUfToday() {
        var uri = UriComponentsBuilder.fromUriString(baseUrl + contextPath + endPointUf)
                .queryParam("apikey", apiKey)
                .queryParam("formato", "json")
                .build()
                .toUri();
        return executeRequest(uri, CmfUfResponse.class, "UF");
    }

    public CmfUfResponse getUfDayToYear(String year, String month, String day) {
        var uri = UriComponentsBuilder.fromUriString(baseUrl + contextPath + endPointUf)
                .pathSegment(year, month, "dias", day)
                .queryParam("apikey", apiKey)
                .queryParam("formato", "json")
                .build()
                .toUri();
        return executeRequest(uri, CmfUfResponse.class, "UF");
    }

    //  UTM
    public CmfUtmResponse getUtmToday() {
        var uri = UriComponentsBuilder.fromUriString(baseUrl + contextPath + endPointUtm)
                .queryParam("apikey", apiKey)
                .queryParam("formato", "json")
                .build()
                .toUri();
        return executeRequest(uri, CmfUtmResponse.class, "UTM");
    }

    public CmfUtmResponse getUtmByMonthAndYear(String year, String month) {

        var uri = UriComponentsBuilder
                .fromUriString(baseUrl + contextPath + endPointUtm)
                .pathSegment(year, month)
                .queryParam("apikey", apiKey)
                .queryParam("formato", "json")
                .build()
                .toUri();

        return executeRequest(uri, CmfUtmResponse.class, "UTM");
    }

    private <T> T executeRequest(URI uri, Class<T> responseType, String type) {
        ufMetrics.recordCall(type);
        Timer.Sample sample = ufMetrics.startTimer();
        try {
            var json = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);
            System.out.println("CMF RESPONSE 👉 " + json);
            return OBJECT_MAPPER.readValue(json, responseType);
        } catch (Exception e) {
            throw new RuntimeException("Error al parsear respuesta CMF", e);
        } finally {
            ufMetrics.stopTimer(sample, type);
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

    public CmfDolarResponse obtenerDolarEspecif(String anho, String mes, String dia){

        var uri = UriComponentsBuilder.fromUriString(baseUrl + contextPath + endPointUsd)
                .pathSegment(anho,mes,"dias",dia)
                .queryParam("apikey",apiKey)
                .queryParam("formato","JSON")
                .build()
                .toUri();


        //Se obtiene el JSON desde CMF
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


}