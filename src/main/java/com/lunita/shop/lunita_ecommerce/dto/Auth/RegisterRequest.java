package com.lunita.shop.lunita_ecommerce.dto.Auth;

import com.lunita.shop.lunita_ecommerce.model.User;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos requeridos para registrar un nuevo usuario.")
public record RegisterRequest(
        @Schema(description = "Nombre completo del usuario.", example = "Rosa Pérez")
        @NotBlank(message = "El nombre completo no puede estar vacío.")
        String fullName,

        @Schema(description = "Email del usuario, debe ser único.", example = "rosa.perez@example.com")
        @NotBlank(message = "El email no puede estar vacío.")
        @Email(message = "El formato del email es inválido.")
        String email,

        @Schema(description = "Contraseña (mínimo 8 caracteres).", example = "Password123")
        @NotBlank(message = "La contraseña no puede estar vacía.")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres.")
        String password,

        User.Role role
) {}
