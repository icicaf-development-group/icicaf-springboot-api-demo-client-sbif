package com.cencosud.cencopay.api_demo_client_sbif.controller;

import com.cencosud.cencopay.api_demo_client_sbif.controllers.UtmController;
import com.cencosud.cencopay.api_demo_client_sbif.dto.UtmResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.UtmService;
import io.opentelemetry.api.OpenTelemetry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UtmController.class)
@Import(UtmControllerTest.TestConfig.class)
class UtmControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UtmService utmService;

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
    void getUtmToday_returns200WithUtmResponse() throws Exception {
        var utmResponse = new UtmResponse("65.000", "2026-04-01");
        when(utmService.getUtmToday()).thenReturn(utmResponse);

        mockMvc.perform(get("/api/utm/today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value("65.000"))
                .andExpect(jsonPath("$.fecha").value("2026-04-01"));
    }

    @Test
    void getUtmByMonthAndYear_returns200WithUtmResponse() throws Exception {
        var utmResponse = new UtmResponse("65.000", "2026-04");
        when(utmService.getUtmByMonthAndYear("2026", "04")).thenReturn(utmResponse);

        mockMvc.perform(get("/api/utm/year-and-month")
                        .param("year", "2026")
                        .param("month", "04"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value("65.000"))
                .andExpect(jsonPath("$.fecha").value("2026-04"));
    }

    @Test
    void getUtmByMonthAndYear_whenInvalidYear_returns400() throws Exception {
        mockMvc.perform(get("/api/utm/year-and-month")
                        .param("year", "26")
                        .param("month", "04"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getUtmByMonthAndYear_whenInvalidMonth_returns400() throws Exception {
        mockMvc.perform(get("/api/utm/year-and-month")
                        .param("year", "2026")
                        .param("month", "13"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getUtmToday_whenResourceAccessException_returns504() throws Exception {
        when(utmService.getUtmToday()).thenThrow(new ResourceAccessException("timeout"));

        mockMvc.perform(get("/api/utm/today"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.status").value(504))
                .andExpect(jsonPath("$.error").value("Gateway Timeout"))
                .andExpect(jsonPath("$.message").value("El servicio externo no respondió a tiempo"));
    }

    @Test
    void getUtmToday_whenGenericException_returns500() throws Exception {
        when(utmService.getUtmToday()).thenThrow(new RuntimeException("unexpected"));

        mockMvc.perform(get("/api/utm/today"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Error interno del servidor"));
    }

    @Test
    void getUtmByMonthAndYear_whenResourceAccessException_returns504() throws Exception {
        when(utmService.getUtmByMonthAndYear("2026", "04")).thenThrow(new ResourceAccessException("timeout"));

        mockMvc.perform(get("/api/utm/year-and-month")
                        .param("year", "2026")
                        .param("month", "04"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.status").value(504));
    }
}