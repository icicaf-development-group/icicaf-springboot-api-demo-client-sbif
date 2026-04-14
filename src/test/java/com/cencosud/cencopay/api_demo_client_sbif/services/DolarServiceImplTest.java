package com.cencosud.cencopay.api_demo_client_sbif.services;

import com.cencosud.cencopay.api_demo_client_sbif.client.CmfSbifClient;
import com.cencosud.cencopay.api_demo_client_sbif.dto.CmfDolarResponse;
import com.cencosud.cencopay.api_demo_client_sbif.dto.DolarResponse;
import com.cencosud.cencopay.api_demo_client_sbif.services.impl.DolarServiceImple;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DolarServiceImpleTest {

    @Mock
    private CmfSbifClient cmfSbifClient;

    @InjectMocks
    private DolarServiceImple dolarService;

    private CmfDolarResponse mockCmfResponse;

    @BeforeEach
    void setUp() {
        // Ajustado a tu estructura: CmfDolarResponse.DolarValor
        var dolarValor = new CmfDolarResponse.DolarValor("950,50", "2026-04-13");
        mockCmfResponse = new CmfDolarResponse(List.of(dolarValor));
    }

    @Test
    void obtenerDolarhoy_returnsDolarResponseMappedCorrectly() {
        // Arrange
        when(cmfSbifClient.obtenerDolarhoy()).thenReturn(mockCmfResponse);

        // Act
        DolarResponse result = dolarService.obtenerDolarhoy();

        // Assert
        assertNotNull(result);
        // Ojo: en tu record DolarResponse usaste 'valuedolar' (d minúscula)
        assertEquals("950,50", result.valuedolar());
        assertEquals("2026-04-13", result.dateDolar());
        verify(cmfSbifClient, times(1)).obtenerDolarhoy();
    }

    @Test
    void obtenerDolarEspecif_returnsDolarResponseMappedCorrectly() {
        // Arrange
        String anho = "2026";
        String mes = "04";
        String dia = "10";
        var dolarValorEspecif = new CmfDolarResponse.DolarValor("945,00", "2026-04-10");
        var responseEspecif = new CmfDolarResponse(List.of(dolarValorEspecif));

        when(cmfSbifClient.obtenerDolarEspecif(anho, mes, dia)).thenReturn(responseEspecif);

        // Act
        DolarResponse result = dolarService.obtenerDolarEspecif(anho, mes, dia);

        // Assert
        assertNotNull(result);
        assertEquals("945,00", result.valuedolar());
        assertEquals("2026-04-10", result.dateDolar());
        verify(cmfSbifClient, times(1)).obtenerDolarEspecif(anho, mes, dia);
    }

    @Test
    void obtenerDolarhoy_whenListIsEmpty_throwsIndexOutOfBoundsException() {
        // Arrange
        // Como tu implementación usa .getFirst() directamente, si la lista está vacía
        // lanzará una excepción de tipo NoSuchElementException o IndexOutOfBounds
        var emptyResponse = new CmfDolarResponse(List.of());
        when(cmfSbifClient.obtenerDolarhoy()).thenReturn(emptyResponse);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            dolarService.obtenerDolarhoy();
        });
    }
}