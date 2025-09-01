package com.lunita.shop.lunita_ecommerce.dto.User;

import com.lunita.shop.lunita_ecommerce.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO para crear o actualizar un usuario")
public record UserRequest(
        @Schema(description = "Email del usuario (debe ser único)",
                example = "usuario@ejemplo.com",
                required = true,
                maxLength = 100)
        @NotBlank(message = "Email es obligatorio")
        @Email(message = "Email debe tener formato válido")
        @Length(max = 100, message = "Email no puede exceder 100 caracteres")
        String email,

        @Schema(description = "Nombre completo del usuario",
                example = "Juan Pérez García",
                required = true,
                minLength = 2,
                maxLength = 100)
        @NotBlank(message = "Nombre completo es obligatorio")
        @Length(min = 2, max = 100, message = "Nombre completo debe tener entre 2 y 100 caracteres")
        String fullName,

        @Schema(description = "Rol del usuario",
                example = "CUSTOMER",
                required = true,
                allowableValues = {"ADMIN", "CUSTOMER"})
        @NotNull(message = "Rol es obligatorio")
        User.Role role,

        @Schema(description = "Contraseña del usuario (mínimo 6 caracteres)",
                example = "password123",
                minLength = 6)
        @Length(min = 6, message = "Password debe tener al menos 6 caracteres")
        String password
) {}
