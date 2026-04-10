package com.cencosud.cencopay.api_demo_client_sbif.controller;

import com.cencosud.cencopay.api_demo_client_sbif.controllers.UfController;
import com.cencosud.cencopay.api_demo_client_sbif.dto.UfResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.UfService;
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
import org.springframework.web.client.ResourceAccessException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UfController.class)
@Import(UfControllerTest.TestConfig.class)
class UfControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UfService ufService;

    @TestConfiguration
    static class TestConfig {
        @Bean
        OpenTelemetry openTelemetry() {
            return OpenTelemetry.noop();
        }

        @Bean
        CacheManager ufCacheManager() {
            return new ConcurrentMapCacheManager("uf");
        }
    }

    @Test
    void getUfToday_returns200WithUfResponse() throws Exception {
        var ufResponse = new UfResponse("38.000,00", "2026-04-09");
        when(ufService.getUfToday()).thenReturn(ufResponse);

        mockMvc.perform(get("/api/uf/today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value("38.000,00"))
                .andExpect(jsonPath("$.fecha").value("2026-04-09"));
    }

    @Test
    void getUfDayToYear_returns200WithUfResponse() throws Exception {
        var ufResponse = new UfResponse("37.500,00", "2026-01-15");
        when(ufService.getUfDayToYear("2026", "01", "15")).thenReturn(ufResponse);

        mockMvc.perform(get("/api/uf/day-to-year")
                        .param("year", "2026")
                        .param("month", "01")
                        .param("day", "15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value("37.500,00"))
                .andExpect(jsonPath("$.fecha").value("2026-01-15"));
    }

    @Test
    void getUfToday_whenResourceAccessException_returns504() throws Exception {
        when(ufService.getUfToday()).thenThrow(new ResourceAccessException("timeout"));

        mockMvc.perform(get("/api/uf/today"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.status").value(504))
                .andExpect(jsonPath("$.error").value("Gateway Timeout"))
                .andExpect(jsonPath("$.message").value("El servicio externo no respondió a tiempo"));
    }

    @Test
    void getUfToday_whenGenericException_returns500() throws Exception {
        when(ufService.getUfToday()).thenThrow(new RuntimeException("unexpected error"));

        mockMvc.perform(get("/api/uf/today"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Error interno del servidor"));
    }

    @Test
    void getUfDayToYear_whenMissingParam_returns500() throws Exception {
        // GlobalExceptionHandler catches MissingServletRequestParameterException as generic Exception → 500
        mockMvc.perform(get("/api/uf/day-to-year")
                        .param("year", "2026")
                        .param("month", "01"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}