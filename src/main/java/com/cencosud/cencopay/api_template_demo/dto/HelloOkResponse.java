package com.cencosud.cencopay.api_template_demo.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record HelloOkResponse(String mensaje, String estado) implements HelloResponse {
}