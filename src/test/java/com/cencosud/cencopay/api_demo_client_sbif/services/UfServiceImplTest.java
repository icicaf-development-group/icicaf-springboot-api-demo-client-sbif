package com.cencosud.cencopay.api_demo_client_sbif.services;

import com.cencosud.cencopay.api_demo_client_sbif.client.CmfSbifClient;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfUfResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.impl.UfServiceImpl;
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
class UfServiceImplTest {

    @Mock
    private CmfSbifClient cmfSbifClient;

    @InjectMocks
    private UfServiceImpl ufService;

    @Test
    void getUfToday_mapsFirstUfValueToUfResponse() {
        var ufValue = new CmfUfResponse.UfValue("38.000,00", "2026-04-09");
        var cmfResponse = new CmfUfResponse(List.of(ufValue));
        when(cmfSbifClient.getUfToday()).thenReturn(cmfResponse);

        var result = ufService.getUfToday();

        assertThat(result.valor()).isEqualTo("38.000,00");
        assertThat(result.fecha()).isEqualTo("2026-04-09");
        verify(cmfSbifClient).getUfToday();
    }

    @Test
    void getUfDayToYear_mapsFirstUfValueToUfResponse() {
        var ufValue = new CmfUfResponse.UfValue("37.500,00", "2026-01-15");
        var cmfResponse = new CmfUfResponse(List.of(ufValue));
        when(cmfSbifClient.getUfDayToYear("2026", "01", "15")).thenReturn(cmfResponse);

        var result = ufService.getUfDayToYear("2026", "01", "15");

        assertThat(result.valor()).isEqualTo("37.500,00");
        assertThat(result.fecha()).isEqualTo("2026-01-15");
        verify(cmfSbifClient).getUfDayToYear("2026", "01", "15");
    }

    @Test
    void getUfToday_whenMultipleValues_returnsFirst() {
        var first = new CmfUfResponse.UfValue("38.000,00", "2026-04-09");
        var second = new CmfUfResponse.UfValue("37.999,00", "2026-04-08");
        when(cmfSbifClient.getUfToday()).thenReturn(new CmfUfResponse(List.of(first, second)));

        var result = ufService.getUfToday();

        assertThat(result.valor()).isEqualTo("38.000,00");
    }

    @Test
    void getUfToday_whenEmptyList_throwsRuntimeException() {
        when(cmfSbifClient.getUfToday()).thenReturn(new CmfUfResponse(Collections.emptyList()));

        assertThatThrownBy(() -> ufService.getUfToday())
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("CMF no retornó valores de UF");
    }

    @Test
    void getUfDayToYear_whenNullList_throwsRuntimeException() {
        when(cmfSbifClient.getUfDayToYear("2026", "01", "15")).thenReturn(new CmfUfResponse(null));

        assertThatThrownBy(() -> ufService.getUfDayToYear("2026", "01", "15"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("CMF no retornó valores de UF");
    }
}