package com.generation.daniel.aerolineaapi.dto.response;

import com.generation.daniel.aerolineaapi.enums.EstadoUsuario;
import com.generation.daniel.aerolineaapi.enums.RolTrabajador;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Datos detallados de un trabajador")
public record TrabajadorResponse(
    @Schema(description = "ID del usuario", example = "3")
    Long id,

    @Schema(description = "Nombre", example = "Marcos")
    String nombre,

    @Schema(description = "Apellido", example = "Gutiérrez")
    String apellido,

    @Schema(description = "Cédula", example = "9876543210")
    String cedula,

    @Schema(description = "Correo electrónico corporativo", example = "marcos.gutierrez@aerolinea.com")
    String email,

    @Schema(description = "Teléfono de contacto", example = "+573109876543")
    String telefono,

    @Schema(description = "Estado del usuario", example = "ACTIVO")
    EstadoUsuario estado,

    @Schema(description = "Nombre de usuario", example = "marcosg")
    String username,

    @Schema(description = "Rol asignado", example = "PILOTO")
    RolTrabajador rol,

    @Schema(description = "Salario asignado", example = "3500.00")
    BigDecimal salario,

    @Schema(description = "Fecha de contratación", example = "2023-01-10")
    LocalDate fechaContratacion,

    @Schema(description = "Área corporativa", example = "Operaciones de Vuelo")
    String area,

    @Schema(description = "Turno asignado", example = "Diurno")
    String turno,

    @Schema(description = "Código exclusivo de empleado", example = "EMP-98765")
    String codigoEmpleado,

    @Schema(description = "Fecha de ingreso al sistema", example = "2026-05-20T21:22:21")
    LocalDateTime fechaCreacion,

    @Schema(description = "Fecha de actualización", example = "2026-05-20T21:22:21")
    LocalDateTime fechaActualizacion
) {}
