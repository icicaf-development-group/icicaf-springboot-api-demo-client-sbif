package com.cencosud.cencopay.api_demo_client_sbif.dto;


import com.fasterxml.jackson.annotation.JsonProperty;


import java.util.List;


public record CmfDolarResponse(
        @JsonProperty("Dolares") List<CmfDolarResponse.DolarValor> dolar)
{
    public record DolarValor(
            @JsonProperty("Valor") String valordolar,
            @JsonProperty("Fecha") String fechadolar
    ) {}


}
