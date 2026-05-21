package com.generation.daniel.aerolineaapi.dto.response;

import com.generation.daniel.aerolineaapi.enums.EstadoAvion;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta con la información del avión")
public record AvionResponse(
    @Schema(description = "ID del avión", example = "1")
    Long id,

    @Schema(description = "Matrícula del avión", example = "HK-5432")
    String matricula,

    @Schema(description = "Estado operacional del avión", example = "ACTIVO")
    EstadoAvion estado,

    @Schema(description = "Detalles del tipo de avión")
    TipoAvionResponse tipoAvion
) {}
