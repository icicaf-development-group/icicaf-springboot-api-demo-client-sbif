package com.cencosud.cencopay.api_demo_client_sbif.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record CmfUtmResponse (
        @JsonProperty("UTMs") List<UtmValue> utm
){
    public record UtmValue(
            @JsonProperty("Valor") String valor,
            @JsonProperty("Fecha") String fecha
    ) {}
}
