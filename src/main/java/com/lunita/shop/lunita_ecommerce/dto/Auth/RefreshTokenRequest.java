package com.lunita.shop.lunita_ecommerce.dto.Auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Token de refresco para obtener un nuevo token de acceso.")
public record RefreshTokenRequest(
        @Schema(example = "a1b2c3d4-...")
        @NotBlank(message = "El token no puede estar vacío.")
        String refreshToken
) {}