package com.cencosud.cencopay.api_demo_client_sbif.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record CmfUfResponse(
        @JsonProperty("UFs") List<UfValue> ufs
) {
    public record UfValue(
            @JsonProperty("Valor") String valor,
            @JsonProperty("Fecha") String fecha
    ) {}

}
