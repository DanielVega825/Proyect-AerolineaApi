package com.generation.daniel.aerolineaapi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Estructura estándar de respuesta de error")
public record ErrorResponse(
    @Schema(description = "Marca de tiempo del error", example = "2026-05-20T21:22:21")
    LocalDateTime timestamp,

    @Schema(description = "Código de estado HTTP", example = "400")
    int status,

    @Schema(description = "Razón o nombre del error HTTP", example = "Bad Request")
    String error,

    @Schema(description = "Mensaje descriptivo del error", example = "El nombre de usuario es obligatorio")
    String message,

    @Schema(description = "Ruta de la solicitud que originó el error", example = "/api/v1/vuelos")
    String path
) {}
