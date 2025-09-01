package com.lunita.shop.lunita_ecommerce.dto.User;

import com.lunita.shop.lunita_ecommerce.model.User;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO para devolver información de un usuario")
public record UserResponse(
        @Schema(description = "ID único del usuario", example = "1")
        Long id,

        @Schema(description = "Email del usuario", example = "usuario@ejemplo.com")
        String email,

        @Schema(description = "Nombre completo del usuario", example = "Juan Pérez García")
        String fullName,

        @Schema(description = "Rol del usuario",
                example = "CUSTOMER",
                allowableValues = {"ADMIN", "CUSTOMER"})
        User.Role role,

        @Schema(description = "Fecha y hora de creación del usuario",
                example = "2024-01-15T10:30:00",
                type = "string",
                format = "date-time")
        LocalDateTime createdAt,

        @Schema(description = "Fecha y hora de última actualización del usuario",
                example = "2024-01-15T10:30:00",
                type = "string",
                format = "date-time")
        LocalDateTime updatedAt
) {
    public static UserResponse fromUser(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}