package com.cencosud.cencopay.api_template_demo.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record HelloTransactionRequest(
        @NotNull
        @Schema(example = "550e8400-e29b-41d4-a716-446655440000")
        UUID cardId,

        @NotNull
        @Schema(example = "Credit")
        CardType cardType,

        @NotNull @Positive
        @Schema(example = "150.00")
        BigDecimal amount,

        @Min(1)
        @Schema(example = "3")
        int installments,

        @NotNull
        @Schema(example = "2026-04-01T12:00:00Z")
        Instant timestamp
) {}