package com.cencosud.cencopay.api_demo_client_sbif.client;

import io.micrometer.core.instrument.MeterRegistry;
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

    private final MeterRegistry meterRegistry = new SimpleMeterRegistry();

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
        cmfSbifClient = new CmfSbifClient(
                restClient,
                meterRegistry,
                "http://test.cmf.cl",
                "/api-sbifv3/recursos_api",
                "/uf",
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
    void getUfToday_whenInvalidJson_throwsRuntimeException() {
        when(restClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(any(URI.class))).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn("invalid-json");

        assertThatThrownBy(() -> cmfSbifClient.getUfToday())
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Error al parsear respuesta CMF");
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
}