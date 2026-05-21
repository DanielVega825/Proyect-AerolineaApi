package com.generation.daniel.aerolineaapi.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Respuesta de autenticación exitosa")
public record AuthResponse(
    @Schema(description = "Token JWT de acceso (válido por 1 día)", example = "eyJhbGciOiJIUzI1NiJ9...")
    String token,

    @Schema(description = "Token JWT de refresco (válido por 7 días)", example = "eyJhbGciOiJIUzI1NiJ9...")
    String refreshToken,

    @Schema(description = "Nombre de usuario", example = "admin")
    String username,

    @Schema(description = "Roles y permisos asignados al usuario", example = "[\"ROLE_ADMIN\"]")
    List<String> roles
) {}
