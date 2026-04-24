package cl.tempo.challenge.calculation.infrastructure.inbound.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Respuesta del cálculo")
public record CalculationResponse(
        @Schema(description = "Resultado final", example = "11.0")
        BigDecimal result) { }
