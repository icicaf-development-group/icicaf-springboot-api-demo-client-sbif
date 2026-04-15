package com.cencosud.cencopay.api_demo_client_sbif.exception;

import com.fasterxml.jackson.core.JsonParseException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private HttpServletRequest mockRequest(String uri) {
        var req = mock(HttpServletRequest.class);
        when(req.getRequestURI()).thenReturn(uri);
        return req;
    }

    @Test
    void handleJsonParseException_returns502() {
        var response = handler.handleJsonParseException(
                new JsonParseException(null, "invalid response"),
                mockRequest("/api/uf/today"));

        assertThat(response.getStatusCode().value()).isEqualTo(502);
        assertThat(response.getBody()).containsEntry("error", "Bad Gateway");
        assertThat(response.getBody()).containsEntry("message", "La respuesta del servicio externo no es válida");
    }
}