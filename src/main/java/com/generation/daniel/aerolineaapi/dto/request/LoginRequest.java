package com.generation.daniel.aerolineaapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Solicitud de inicio de sesión")
public record LoginRequest(
    @Schema(description = "Nombre de usuario", example = "admin")
    @NotBlank(message = "El nombre de usuario no puede estar vacío")
    String username,

    @Schema(description = "Contraseña", example = "Admin123*")
    @NotBlank(message = "La contraseña no puede estar vacía")
    String password
) {}
