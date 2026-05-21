package com.generation.daniel.aerolineaapi.dto.response;

import com.generation.daniel.aerolineaapi.enums.EstadoUsuario;
import com.generation.daniel.aerolineaapi.enums.CategoriaCliente;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Datos detallados de un cliente")
public record ClienteResponse(
    @Schema(description = "ID del usuario", example = "2")
    Long id,

    @Schema(description = "Nombre", example = "Carlos")
    String nombre,

    @Schema(description = "Apellido", example = "Gómez")
    String apellido,

    @Schema(description = "Cédula", example = "1234567890")
    String cedula,

    @Schema(description = "Correo electrónico", example = "carlos.gomez@gmail.com")
    String email,

    @Schema(description = "Teléfono de contacto", example = "+573001234567")
    String telefono,

    @Schema(description = "Estado del usuario", example = "ACTIVO")
    EstadoUsuario estado,

    @Schema(description = "Nombre de usuario", example = "carlosg")
    String username,

    @Schema(description = "Fecha de nacimiento", example = "1990-05-15")
    LocalDate fechaNacimiento,

    @Schema(description = "Nacionalidad", example = "Colombiana")
    String nacionalidad,

    @Schema(description = "Millas acumuladas", example = "2500")
    Integer millasAcumuladas,

    @Schema(description = "Categoría de cliente", example = "BRONCE")
    CategoriaCliente categoriaCliente,

    @Schema(description = "Número de pasaporte", example = "AP123456")
    String pasaporte,

    @Schema(description = "Dirección residencial", example = "Calle 100 #15-30, Bogotá")
    String direccion,

    @Schema(description = "Fecha de registro", example = "2026-05-20T21:22:21")
    LocalDateTime fechaCreacion,

    @Schema(description = "Fecha de última modificación", example = "2026-05-20T21:22:21")
    LocalDateTime fechaActualizacion
) {}
