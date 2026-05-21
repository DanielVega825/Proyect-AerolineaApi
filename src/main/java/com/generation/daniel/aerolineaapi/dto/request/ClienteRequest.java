package com.generation.daniel.aerolineaapi.dto.request;

import com.generation.daniel.aerolineaapi.enums.EstadoUsuario;
import com.generation.daniel.aerolineaapi.enums.CategoriaCliente;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Solicitud de creación o edición administrativa de un cliente")
public record ClienteRequest(
    @Schema(description = "Nombre", example = "Carlos")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    String nombre,

    @Schema(description = "Apellido", example = "Gómez")
    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
    String apellido,

    @Schema(description = "Cédula", example = "1234567890")
    @NotBlank(message = "La cédula es obligatoria")
    @Pattern(regexp = "^[0-9]{8,10}$", message = "La cédula debe ser numérica y tener entre 8 y 10 dígitos")
    String cedula,

    @Schema(description = "Correo electrónico", example = "carlos.gomez@gmail.com")
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato de email es inválido")
    String email,

    @Schema(description = "Teléfono de contacto", example = "+573001234567")
    @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
    String telefono,

    @Schema(description = "Nombre de usuario", example = "carlosg")
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 4, max = 20, message = "El username debe tener entre 4 y 20 caracteres")
    String username,

    @Schema(description = "Contraseña (enviar solo al crear o si se desea cambiar)", example = "Carlos123*")
    String password,

    @Schema(description = "Estado del usuario en el sistema", example = "ACTIVO")
    @NotNull(message = "El estado del usuario es obligatorio")
    EstadoUsuario estado,

    @Schema(description = "Fecha de nacimiento", example = "1990-05-15")
    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe estar en el pasado")
    LocalDate fechaNacimiento,

    @Schema(description = "Nacionalidad", example = "Colombiana")
    @NotBlank(message = "La nacionalidad es obligatoria")
    String nacionalidad,

    @Schema(description = "Número de pasaporte", example = "AP123456")
    @NotBlank(message = "El pasaporte es obligatorio")
    String pasaporte,

    @Schema(description = "Dirección de residencia", example = "Calle 100 #15-30, Bogotá")
    String direccion,

    @Schema(description = "Categoría de cliente fidelizado", example = "BRONCE")
    @NotNull(message = "La categoría del cliente es obligatoria")
    CategoriaCliente categoriaCliente
) {}
