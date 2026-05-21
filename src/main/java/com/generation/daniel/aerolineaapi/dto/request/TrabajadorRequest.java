package com.generation.daniel.aerolineaapi.dto.request;

import com.generation.daniel.aerolineaapi.enums.EstadoUsuario;
import com.generation.daniel.aerolineaapi.enums.RolTrabajador;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Solicitud de creación o edición de un trabajador")
public record TrabajadorRequest(
    @Schema(description = "Nombre", example = "Marcos")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    String nombre,

    @Schema(description = "Apellido", example = "Gutiérrez")
    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
    String apellido,

    @Schema(description = "Cédula", example = "9876543210")
    @NotBlank(message = "La cédula es obligatoria")
    @Pattern(regexp = "^[0-9]{8,10}$", message = "La cédula debe ser numérica y tener entre 8 y 10 dígitos")
    String cedula,

    @Schema(description = "Correo electrónico corporativo", example = "marcos.gutierrez@aerolinea.com")
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato de email es inválido")
    String email,

    @Schema(description = "Teléfono de contacto", example = "+573109876543")
    @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
    String telefono,

    @Schema(description = "Nombre de usuario", example = "marcosg")
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 4, max = 20, message = "El username debe tener entre 4 y 20 caracteres")
    String username,

    @Schema(description = "Contraseña (enviar solo al crear o si se desea cambiar)", example = "Marcos123*")
    String password,

    @Schema(description = "Estado laboral en el sistema", example = "ACTIVO")
    @NotNull(message = "El estado del usuario es obligatorio")
    EstadoUsuario estado,

    @Schema(description = "Rol dentro de la aerolínea", example = "PILOTO")
    @NotNull(message = "El rol es obligatorio")
    RolTrabajador rol,

    @Schema(description = "Salario asignado", example = "3500.00")
    @NotNull(message = "El salario es obligatorio")
    @Positive(message = "El salario debe ser un valor positivo")
    BigDecimal salario,

    @Schema(description = "Fecha de contratación", example = "2023-01-10")
    @NotNull(message = "La fecha de contratación es obligatoria")
    @PastOrPresent(message = "La fecha de contratación debe estar en el pasado o presente")
    LocalDate fechaContratacion,

    @Schema(description = "Área de trabajo", example = "Operaciones de Vuelo")
    @NotBlank(message = "El área es obligatoria")
    String area,

    @Schema(description = "Turno laboral asignado", example = "Diurno")
    @NotBlank(message = "El turno es obligatorio")
    String turno,

    @Schema(description = "Código único de empleado", example = "EMP-98765")
    @NotBlank(message = "El código de empleado es obligatorio")
    String codigoEmpleado
) {}
