package com.generation.daniel.aerolineaapi.dto.response;

import com.generation.daniel.aerolineaapi.enums.TipoPasajero;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Datos detallados de un pasajero")
public record PasajeroResponse(
    @Schema(description = "ID del pasajero", example = "1")
    Long id,

    @Schema(description = "Nombre", example = "Alejandro")
    String nombre,

    @Schema(description = "Apellido", example = "Gómez")
    String apellido,

    @Schema(description = "Email", example = "alejandro.gomez@gmail.com")
    String email,

    @Schema(description = "Documento de identidad", example = "1098765432")
    String documento,

    @Schema(description = "Número de pasaporte", example = "AP987654")
    String numeroPasaporte,

    @Schema(description = "Fecha de nacimiento", example = "2015-08-20")
    LocalDate fechaNacimiento,

    @Schema(description = "Nacionalidad", example = "Colombiana")
    String nacionalidad,

    @Schema(description = "Contacto de emergencia", example = "Juan Gómez (+573009876543)")
    String contactoEmergencia,

    @Schema(description = "Tipo de pasajero", example = "NINO")
    TipoPasajero tipoPasajero,

    @Schema(description = "ID del cliente titular asociado", example = "1")
    Long clienteId
) {}
