package com.generation.daniel.aerolineaapi.dto.response;

import com.generation.daniel.aerolineaapi.enums.ClaseVuelo;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta con la información del asiento")
public record AsientoResponse(
    @Schema(description = "ID del asiento", example = "1")
    Long id,

    @Schema(description = "Número de asiento", example = "12C")
    String numeroAsiento,

    @Schema(description = "Clase de cabina asociada al asiento", example = "ECONOMICA")
    ClaseVuelo clase,

    @Schema(description = "Disponibilidad del asiento para el vuelo solicitado", example = "true")
    Boolean disponible
) {}
