package com.generation.daniel.aerolineaapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Solicitud de renovación de token de acceso")
public record RefreshRequest(
    @Schema(description = "Token de refresco obtenido en el login", example = "eyJhbGciOiJIUzI1NiJ9...")
    @NotBlank(message = "El refresh token no puede estar vacío")
    String refreshToken
) {}
