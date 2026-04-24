package cl.tempo.challenge.shared.dto;


import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Error de la API")
public record ErrorResponse(
        String message,
        String error,
        int status,
        String path,
        LocalDateTime timestamp) { }
