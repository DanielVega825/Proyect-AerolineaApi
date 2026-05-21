package com.generation.daniel.aerolineaapi.dto.response;

import com.generation.daniel.aerolineaapi.enums.EstadoVuelo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Datos detallados de un vuelo")
public record VueloResponse(
    @Schema(description = "Identificador único de base de datos", example = "1")
    Long id,

    @Schema(description = "Origen del vuelo", example = "Bogotá (BOG)")
    String origen,

    @Schema(description = "Destino del vuelo", example = "Miami (MIA)")
    String destino,

    @Schema(description = "Fecha y hora programada", example = "2026-08-15T14:30:00")
    LocalDateTime fechaHora,

    @Schema(description = "Estado actual", example = "PROGRAMADO")
    EstadoVuelo estado,

    @Schema(description = "Avión asignado al vuelo")
    AvionResponse avion
) {}
