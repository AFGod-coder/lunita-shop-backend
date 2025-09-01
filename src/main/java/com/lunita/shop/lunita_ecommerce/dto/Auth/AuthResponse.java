package com.lunita.shop.lunita_ecommerce.dto.Auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lunita.shop.lunita_ecommerce.model.User;

import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Respuesta de autenticación que contiene tokens e información del usuario")
public record AuthResponse(
        @Schema(description = "JWT access token para autorización",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String accessToken,

        @Schema(description = "JWT refresh token para renovar el access token",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                nullable = true)
        String refreshToken,

        @Schema(description = "Email del usuario autenticado",
                example = "usuario@ejemplo.com",
                nullable = true)
        String email,

        @Schema(description = "Nombre completo del usuario",
                example = "Juan Pérez",
                nullable = true)
        String fullName,

        @Schema(description = "Rol del usuario",
                example = "CUSTOMER",
                implementation = User.Role.class,
                nullable = true)
        User.Role role,

        @Schema(description = "Mensaje informativo (usado en respuestas de error o confirmación)",
                example = "Usuario registrado exitosamente",
                nullable = true)
        String message
) {
    public AuthResponse(String accessToken, String refreshToken, User user) {
        this(accessToken, refreshToken, user.getEmail(), user.getFullName(), user.getRole(), null);
    }

    public AuthResponse(String accessToken, User user) {
        this(accessToken, null, user.getEmail(), user.getFullName(), user.getRole(), null);
    }

    public AuthResponse(String message) {
        this(null, null, null, null, null, message);
    }
}