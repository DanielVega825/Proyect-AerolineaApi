package com.generation.daniel.aerolineaapi.dto.request;

import com.generation.daniel.aerolineaapi.enums.TipoPasajero;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Solicitud de creación o edición de un pasajero")
public record PasajeroRequest(
    @Schema(description = "Nombre", example = "Alejandro")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    String nombre,

    @Schema(description = "Apellido", example = "Gómez")
    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
    String apellido,

    @Schema(description = "Correo electrónico del pasajero", example = "alejandro.gomez@gmail.com")
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato de email es inválido")
    String email,

    @Schema(description = "Documento nacional de identidad", example = "1098765432")
    @NotBlank(message = "El documento es obligatorio")
    String documento,

    @Schema(description = "Número de pasaporte del pasajero", example = "AP987654")
    @NotBlank(message = "El pasaporte es obligatorio")
    String numeroPasaporte,

    @Schema(description = "Fecha de nacimiento del pasajero", example = "2015-08-20")
    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe estar en el pasado")
    LocalDate fechaNacimiento,

    @Schema(description = "Nacionalidad del pasajero", example = "Colombiana")
    @NotBlank(message = "La nacionalidad es obligatoria")
    String nacionalidad,

    @Schema(description = "Contacto de emergencia", example = "Juan Gómez (+573009876543)")
    String contactoEmergencia,

    @Schema(description = "Tipo de pasajero según edad", example = "NINO")
    @NotNull(message = "El tipo de pasajero es obligatorio")
    TipoPasajero tipoPasajero,

    @Schema(description = "ID del cliente titular al que pertenece el pasajero", example = "1")
    @NotNull(message = "El cliente titular (clienteId) es obligatorio")
    Long clienteId
) {}
