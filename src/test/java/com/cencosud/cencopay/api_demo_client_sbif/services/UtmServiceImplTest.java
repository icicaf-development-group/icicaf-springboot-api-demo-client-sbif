package com.cencosud.cencopay.api_demo_client_sbif.services;

import com.cencosud.cencopay.api_demo_client_sbif.client.CmfSbifClient;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfUtmResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.impl.UtmServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UtmServiceImplTest {

    @Mock
    private CmfSbifClient cmfSbifClient;

    @InjectMocks
    private UtmServiceImpl utmService;

    @Test
    void getUtmToday_mapsFirstUtmValueToUtmResponse() {
        var utmValue = new CmfUtmResponse.UtmValue("65.000", "2026-04-01");
        var cmfResponse = new CmfUtmResponse(List.of(utmValue));
        when(cmfSbifClient.getUtmToday()).thenReturn(cmfResponse);

        var result = utmService.getUtmToday();

        assertThat(result.valor()).isEqualTo("65.000");
        assertThat(result.fecha()).isEqualTo("2026-04-01");
        verify(cmfSbifClient).getUtmToday();
    }

    @Test
    void getUtmByMonthAndYear_mapsFirstUtmValueToUtmResponse() {
        var utmValue = new CmfUtmResponse.UtmValue("64.500", "2026-01");
        var cmfResponse = new CmfUtmResponse(List.of(utmValue));
        when(cmfSbifClient.getUtmByMonthAndYear("2026", "01")).thenReturn(cmfResponse);

        var result = utmService.getUtmByMonthAndYear("2026", "01");

        assertThat(result.valor()).isEqualTo("64.500");
        assertThat(result.fecha()).isEqualTo("2026-01");
        verify(cmfSbifClient).getUtmByMonthAndYear("2026", "01");
    }

    @Test
    void getUtmToday_whenMultipleValues_returnsFirst() {
        var first = new CmfUtmResponse.UtmValue("65.000", "2026-04-01");
        var second = new CmfUtmResponse.UtmValue("64.999", "2026-03-01");
        when(cmfSbifClient.getUtmToday()).thenReturn(new CmfUtmResponse(List.of(first, second)));

        var result = utmService.getUtmToday();

        assertThat(result.valor()).isEqualTo("65.000");
    }

    @Test
    void getUtmToday_whenEmptyList_throwsRuntimeException() {
        when(cmfSbifClient.getUtmToday()).thenReturn(new CmfUtmResponse(Collections.emptyList()));

        assertThatThrownBy(() -> utmService.getUtmToday())
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("CMF no retornó valores de UTM");
    }

    @Test
    void getUtmToday_whenNullList_throwsRuntimeException() {
        when(cmfSbifClient.getUtmToday()).thenReturn(new CmfUtmResponse(null));

        assertThatThrownBy(() -> utmService.getUtmToday())
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("CMF no retornó valores de UTM");
    }

    @Test
    void getUtmByMonthAndYear_whenEmptyList_throwsRuntimeException() {
        when(cmfSbifClient.getUtmByMonthAndYear("2026", "04"))
                .thenReturn(new CmfUtmResponse(Collections.emptyList()));

        assertThatThrownBy(() -> utmService.getUtmByMonthAndYear("2026", "04"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("CMF no retornó valores de UTM");
    }

    @Test
    void getUtmByMonthAndYear_whenNullList_throwsRuntimeException() {
        when(cmfSbifClient.getUtmByMonthAndYear("2026", "01")).thenReturn(new CmfUtmResponse(null));

        assertThatThrownBy(() -> utmService.getUtmByMonthAndYear("2026", "01"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("CMF no retornó valores de UTM");
    }
}