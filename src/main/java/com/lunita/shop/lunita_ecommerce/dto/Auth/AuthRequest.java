package com.lunita.shop.lunita_ecommerce.dto.Auth;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales para iniciar sesión.")
public record AuthRequest(
        @Schema(example = "rosa.perez@example.com")
        @NotBlank @Email String email,
        @Schema(example = "Password123")
        @NotBlank String password
) {}