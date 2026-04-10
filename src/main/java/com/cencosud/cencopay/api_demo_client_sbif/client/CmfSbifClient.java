package com.cencosud.cencopay.api_demo_client_sbif.client;

import com.cencosud.cencopay.api_demo_client_sbif.config.UfMetrics;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfUfResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Timer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class CmfSbifClient {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final RestClient restClient;
    private final UfMetrics ufMetrics;
    private final String baseUrl;
    private final String contextPath;
    private final String endPointUf;
    private final String apiKey;

    public CmfSbifClient(
            RestClient restClient,
            UfMetrics ufMetrics,
            @Value("${app-config.cmf.sbif.base-url}") String baseUrl,
            @Value("${app-config.cmf.sbif.context-path}") String contextPath,
            @Value("${app-config.cmf.sbif.end-point-uf}") String endPointUf,
            @Value("${app-config.cmf.sbif.api-key}") String apiKey) {
        this.restClient = restClient;
        this.ufMetrics = ufMetrics;
        this.baseUrl = baseUrl;
        this.contextPath = contextPath;
        this.endPointUf = endPointUf;
        this.apiKey = apiKey;
    }

    public CmfUfResponse getUfToday() {
        ufMetrics.recordCall();
        Timer.Sample sample = ufMetrics.startTimer();

        var uri = UriComponentsBuilder.fromUriString(baseUrl + contextPath + endPointUf)
                .queryParam("apikey", apiKey)
                .queryParam("formato", "json")
                .build()
                .toUri();

        var json = restClient.get()
                .uri(uri)
                .retrieve()
                .body(String.class);

        try {
            return OBJECT_MAPPER.readValue(json, CmfUfResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Error al parsear respuesta CMF", e);
        } finally {
            ufMetrics.stopTimer(sample);
        }
    }

    public CmfUfResponse getUfDayToYear(String year, String month, String day) {
        ufMetrics.recordCall();
        Timer.Sample sample = ufMetrics.startTimer();

        var endPointUfDayToYear = "/" + year + "/" + month + "/dias/" + day;

        var uri = UriComponentsBuilder.fromUriString(baseUrl + contextPath + endPointUf + endPointUfDayToYear)
                .queryParam("apikey", apiKey)
                .queryParam("formato", "json")
                .build()
                .toUri();

        var json = restClient.get()
                .uri(uri)
                .retrieve()
                .body(String.class);

        try {
            return OBJECT_MAPPER.readValue(json, CmfUfResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Error al parsear respuesta CMF", e);
        } finally {
            ufMetrics.stopTimer(sample);
        }
    }
}