package com.cencosud.cencopay.api_demo_client_sbif.controller;

import com.cencosud.cencopay.api_demo_client_sbif.controllers.DolarController;
import com.cencosud.cencopay.api_demo_client_sbif.dto.DolarResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.DolarService;
import io.opentelemetry.api.OpenTelemetry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DolarController.class)
@Import(DolarControllerTest.TestConfig.class)
class DolarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DolarService dolarService;

    @TestConfiguration
    static class TestConfig {
        @Bean
        OpenTelemetry openTelemetry() {
            return OpenTelemetry.noop();
        }

        @Bean
        CacheManager dolarCacheManager() {
            return new ConcurrentMapCacheManager("dolar");
        }
    }

    @Test
    void obtenerDolarhoy_returns200WithDolarResponse() throws Exception {
        var dolarResponse = new DolarResponse("950,50", "2026-04-13");
        when(dolarService.obtenerDolarhoy()).thenReturn(dolarResponse);

        mockMvc.perform(get("/api/usd/usd-Today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value("950,50"))
                .andExpect(jsonPath("$.fecha").value("2026-04-13"));
    }

    @Test
    void obtenerDolarEspecif_returns200WithDolarResponse() throws Exception {
        var dolarResponse = new DolarResponse("940,00", "2026-01-15");
        when(dolarService.obtenerDolarEspecif("2026", "01", "15")).thenReturn(dolarResponse);

        mockMvc.perform(get("/api/usd/day-to-year")
                        .param("year", "2026")
                        .param("month", "01")
                        .param("day", "15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value("940,00"))
                .andExpect(jsonPath("$.fecha").value("2026-01-15"));
    }

    @Test
    void obtenerDolarEspecif_whenInvalidYear_returns400() throws Exception {
        // En tu controlador @Size(min=4, max=4)
        mockMvc.perform(get("/api/usd/day-to-year")
                        .param("year", "26")
                        .param("month", "01")
                        .param("day", "15"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void obtenerDolarEspecif_whenInvalidMonth_returns400() throws Exception {
        // En tu controlador @Pattern(regexp = "\\d{2}")
        mockMvc.perform(get("/api/usd/day-to-year")
                        .param("year", "2026")
                        .param("month", "1") // Solo un dígito falla el patrón \\d{2}
                        .param("day", "15"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void obtenerDolarhoy_whenResourceAccessException_returns504() throws Exception {
        when(dolarService.obtenerDolarhoy()).thenThrow(new ResourceAccessException("timeout"));

        mockMvc.perform(get("/api/usd/usd-Today"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.status").value(504));
    }

    @Test
    void obtenerDolarhoy_whenHttpClientErrorException_returns502() throws Exception {
        when(dolarService.obtenerDolarhoy()).thenThrow(HttpClientErrorException.create(
                org.springframework.http.HttpStatus.UNAUTHORIZED, "Unauthorized", null, null, null));

        mockMvc.perform(get("/api/usd/usd-Today"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502));
    }

    @Test
    void obtenerDolarhoy_whenGenericException_returns500() throws Exception {
        when(dolarService.obtenerDolarhoy()).thenThrow(new RuntimeException("Error inesperado"));

        mockMvc.perform(get("/api/usd/usd-Today"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}