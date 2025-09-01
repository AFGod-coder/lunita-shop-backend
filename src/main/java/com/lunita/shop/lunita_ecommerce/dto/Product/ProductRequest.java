package com.lunita.shop.lunita_ecommerce.dto.Product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "DTO para la creación y actualización de productos")
public record ProductRequest(

        @Schema(description = "Nombre del producto", example = "Laptop Pro X15")
        @NotBlank(message = "El nombre del producto no puede estar vacío.")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres.")
        String name,

        @Schema(description = "Descripción detallada del producto", example = "Potente laptop con 16GB RAM y 512GB SSD.")
        @NotBlank(message = "La descripción no puede estar vacía.")
        String description,

        @Schema(description = "Precio del producto. Debe ser mayor que cero.", example = "1250.99")
        @NotNull(message = "El precio es obligatorio.")
        @Positive(message = "El precio debe ser un número positivo.")
        BigDecimal price,

        @Schema(description = "Cantidad en stock. No puede ser negativo.", example = "50")
        @NotNull(message = "El stock es obligatorio.")
        @Min(value = 0, message = "El stock no puede ser negativo.")
        Integer stock,

        @Schema(description = "Categoría del producto.", example = "Electrónica")
        @NotBlank(message = "La categoría no puede estar vacía.")
        String category,

        @Schema(description = "Indica si el producto está activo y a la venta.", example = "true")
        @NotNull(message = "El estado 'activo' es obligatorio.")
        Boolean active
) {}
