package com.generation.daniel.aerolineaapi.dto.request;

import com.generation.daniel.aerolineaapi.enums.EstadoAvion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Solicitud para registrar un nuevo avión físico")
public record AvionRequest(
    @Schema(description = "Matrícula única del avión", example = "HK-5432")
    @NotBlank(message = "La matrícula es obligatoria")
    @Size(min = 3, max = 20, message = "La matrícula debe tener entre 3 y 20 caracteres")
    String matricula,

    @Schema(description = "Estado operacional del avión", example = "ACTIVO")
    @NotNull(message = "El estado del avión es obligatorio")
    EstadoAvion estado,

    @Schema(description = "ID del tipo de avión", example = "1")
    @NotNull(message = "El tipoAvionId es obligatorio")
    Long tipoAvionId
) {}
