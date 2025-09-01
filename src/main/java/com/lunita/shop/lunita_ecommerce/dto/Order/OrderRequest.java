package com.lunita.shop.lunita_ecommerce.dto.Order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Solicitud para crear un nuevo pedido")
public record OrderRequest(
        @Schema(description = "Lista de items del pedido",
                required = true)
        @NotNull(message = "Items son requeridos")
        @Size(min = 1, message = "El pedido debe tener al menos un item")
        List<OrderItemRequest> items
) {}
