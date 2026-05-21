package com.generation.daniel.aerolineaapi.dto.request;

import com.generation.daniel.aerolineaapi.enums.EstadoVuelo;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Solicitud de creación o edición de un vuelo")
public record VueloRequest(
    @Schema(description = "Aeropuerto o ciudad de origen", example = "Bogotá (BOG)")
    @NotBlank(message = "El origen es obligatorio")
    @Size(min = 3, max = 100, message = "El origen debe tener entre 3 y 100 caracteres")
    String origen,

    @Schema(description = "Aeropuerto o ciudad de destino", example = "Miami (MIA)")
    @NotBlank(message = "El destino es obligatorio")
    @Size(min = 3, max = 100, message = "El destino debe tener entre 3 y 100 caracteres")
    String destino,

    @Schema(description = "Fecha y hora del vuelo", example = "2026-08-15T14:30:00")
    @NotNull(message = "La fecha y hora del vuelo son obligatorias")
    @Future(message = "La fecha y hora del vuelo deben ser en el futuro")
    LocalDateTime fechaHora,

    @Schema(description = "Estado actual del vuelo", example = "PROGRAMADO")
    @NotNull(message = "El estado del vuelo es obligatorio")
    EstadoVuelo estado,

    @Schema(description = "ID del avión asignado al vuelo", example = "1")
    @NotNull(message = "El avionId es obligatorio")
    Long avionId
) {}
