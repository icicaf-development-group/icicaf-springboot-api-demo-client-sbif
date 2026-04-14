package com.cencosud.cencopay.api_demo_client_sbif.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record CmfDolarResponse(
        @JsonProperty("Dolares") List<CmfDolarResponse.DolarValor> dolar)
{
    public record DolarValor(
            @JsonProperty("Valor") String valueDolar,
            @JsonProperty("Fecha") String dateDolar
    ) {}


    public record DolarError(
            @JsonProperty("CodigoHTTP") int codigoHttp,
            @JsonProperty("CodigoError") int codigoError,
            @JsonProperty("Mensaje") String mensaje
    ) {}
}
