package com.cencosud.cencopay.api_demo_client_sbif.client;

import com.cencosud.cencopay.api_demo_client_sbif.config.UfMetrics;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"unchecked", "rawtypes"})
class CmfSbifClientTest {

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    private SimpleMeterRegistry meterRegistry;
    private UfMetrics ufMetrics;
    private CmfSbifClient cmfSbifClient;

    private static final String VALID_UF_JSON = """
            {
              "UFs": [
                {
                  "Valor": "38.000,00",
                  "Fecha": "2026-04-09"
                }
              ]
            }
            """;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        ufMetrics = new UfMetrics(meterRegistry);
        cmfSbifClient = new CmfSbifClient(
                restClient,
                ufMetrics,
                "http://test.cmf.cl",
                "/api-sbifv3/recursos_api",
                "/uf",
                "/utm",
                "test-api-key"
        );
    }

    @Test
    void getUfToday_parsesResponseCorrectly() {
        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(URI.class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(VALID_UF_JSON);

        var result = cmfSbifClient.getUfToday();

        assertThat(result.ufs()).hasSize(1);
        assertThat(result.ufs().getFirst().valor()).isEqualTo("38.000,00");
        assertThat(result.ufs().getFirst().fecha()).isEqualTo("2026-04-09");
    }

    @Test
    void getUfToday_incrementsCallCounterAndRecordsDuration() {
        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(URI.class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(VALID_UF_JSON);

        cmfSbifClient.getUfToday();
        cmfSbifClient.getUfToday();

        assertThat(meterRegistry.find("cmf.api.calls").counter().count()).isEqualTo(2.0);
        assertThat(meterRegistry.find("cmf.api.duration").timer().count()).isEqualTo(2);
    }

    @Test
    void getUfDayToYear_parsesResponseCorrectly() {
        var json = """
                {
                  "UFs": [
                    {
                      "Valor": "37.500,00",
                      "Fecha": "2026-01-15"
                    }
                  ]
                }
                """;

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(URI.class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(json);

        var result = cmfSbifClient.getUfDayToYear("2026", "01", "15");

        assertThat(result.ufs()).hasSize(1);
        assertThat(result.ufs().getFirst().valor()).isEqualTo("37.500,00");
        assertThat(result.ufs().getFirst().fecha()).isEqualTo("2026-01-15");
    }

    @Test
    void getUfDayToYear_incrementsCallCounterAndRecordsDuration() {
        var json = """
                {
                  "UFs": [
                    {
                      "Valor": "37.500,00",
                      "Fecha": "2026-01-15"
                    }
                  ]
                }
                """;

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(URI.class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(json);

        cmfSbifClient.getUfDayToYear("2026", "01", "15");

        assertThat(meterRegistry.find("cmf.api.calls").counter().count()).isEqualTo(1.0);
        assertThat(meterRegistry.find("cmf.api.duration").timer().count()).isEqualTo(1);
    }

    @Test
    void getUfToday_whenInvalidJson_throwsRuntimeExceptionAndStillRecordsMetrics() {
        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(URI.class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn("invalid-json");

        assertThatThrownBy(() -> cmfSbifClient.getUfToday())
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Error al parsear respuesta CMF");

        assertThat(meterRegistry.find("cmf.api.calls").counter().count()).isEqualTo(1.0);
        assertThat(meterRegistry.find("cmf.api.duration").timer().count()).isEqualTo(1);
    }

    @Test
    void getUfDayToYear_whenInvalidJson_throwsRuntimeException() {
        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(URI.class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn("not-valid");

        assertThatThrownBy(() -> cmfSbifClient.getUfDayToYear("2026", "01", "15"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Error al parsear respuesta CMF");
    }

    // --- UTM ---

    private static final String VALID_UTM_JSON = """
            {
              "UTMs": [
                {
                  "Valor": "65.000",
                  "Fecha": "2026-04-01"
                }
              ]
            }
            """;

    @Test
    void getUtmToday_parsesResponseCorrectly() {
        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(URI.class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(VALID_UTM_JSON);

        var result = cmfSbifClient.getUtmToday();

        assertThat(result.utm()).hasSize(1);
        assertThat(result.utm().getFirst().valor()).isEqualTo("65.000");
        assertThat(result.utm().getFirst().fecha()).isEqualTo("2026-04-01");
    }

    @Test
    void getUtmByMonthAndYear_parsesResponseCorrectly() {
        var json = """
                {
                  "UTMs": [
                    {
                      "Valor": "64.500",
                      "Fecha": "2026-01"
                    }
                  ]
                }
                """;

        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(URI.class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(json);

        var result = cmfSbifClient.getUtmByMonthAndYear("2026", "01");

        assertThat(result.utm()).hasSize(1);
        assertThat(result.utm().getFirst().valor()).isEqualTo("64.500");
        assertThat(result.utm().getFirst().fecha()).isEqualTo("2026-01");
    }

    @Test
    void getUtmToday_whenInvalidJson_throwsRuntimeException() {
        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(URI.class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn("invalid-json");

        assertThatThrownBy(() -> cmfSbifClient.getUtmToday())
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Error al parsear respuesta CMF");
    }

    @Test
    void getUtmByMonthAndYear_whenInvalidJson_throwsRuntimeException() {
        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(URI.class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn("not-valid");

        assertThatThrownBy(() -> cmfSbifClient.getUtmByMonthAndYear("2026", "01"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Error al parsear respuesta CMF");
    }
}