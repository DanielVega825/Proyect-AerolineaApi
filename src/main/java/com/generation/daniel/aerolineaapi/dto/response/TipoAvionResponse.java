package com.generation.daniel.aerolineaapi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta con la información del tipo de avión")
public record TipoAvionResponse(
    @Schema(description = "ID del tipo de avión", example = "1")
    Long id,

    @Schema(description = "Modelo de la aeronave", example = "Boeing 737-800")
    String modelo,

    @Schema(description = "Capacidad de pasajeros", example = "160")
    Integer capacidad,

    @Schema(description = "Fabricante de la aeronave", example = "Boeing")
    String fabricante
) {}
