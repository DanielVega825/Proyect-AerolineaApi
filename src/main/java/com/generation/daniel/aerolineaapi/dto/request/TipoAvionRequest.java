package com.generation.daniel.aerolineaapi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Solicitud para registrar un nuevo tipo de avión")
public record TipoAvionRequest(
    @Schema(description = "Modelo de la aeronave", example = "Boeing 737-800")
    @NotBlank(message = "El modelo es obligatorio")
    String modelo,

    @Schema(description = "Capacidad máxima de pasajeros", example = "160")
    @NotNull(message = "La capacidad es obligatoria")
    @Positive(message = "La capacidad debe ser un número positivo")
    Integer capacidad,

    @Schema(description = "Fabricante de la aeronave", example = "Boeing")
    @NotBlank(message = "El fabricante es obligatorio")
    String fabricante
) {}
