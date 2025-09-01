package com.lunita.shop.lunita_ecommerce.dto.Order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Solicitud para agregar un item al pedido")
public record OrderItemRequest(
        @Schema(description = "ID del producto a agregar al pedido",
                example = "1",
                required = true)
        @NotNull(message = "Product ID es requerido")
        Long productId,

        @Schema(description = "Cantidad del producto",
                example = "2",
                required = true,
                minimum = "1")
        @NotNull(message = "Cantidad es requerida")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        Integer quantity
) {}