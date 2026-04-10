package com.cencosud.cencopay.api_demo_client_sbif;

import io.opentelemetry.api.OpenTelemetry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class ApiDemoClientSbifApplicationTests {

    // Prevent OpenTelemetrySdk.buildAndRegisterGlobal() from conflicting across tests
    @MockitoBean
    OpenTelemetry openTelemetry;

    @Test
    void contextLoads() {
    }
}