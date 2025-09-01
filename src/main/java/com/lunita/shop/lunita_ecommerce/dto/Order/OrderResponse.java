package com.lunita.shop.lunita_ecommerce.dto.Order;

import com.lunita.shop.lunita_ecommerce.dto.User.UserResponse;
import com.lunita.shop.lunita_ecommerce.model.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta con información completa del pedido")
public record OrderResponse(
        @Schema(description = "ID del pedido", example = "1")
        Long id,

        @Schema(description = "Información del usuario que realizó el pedido")
        UserResponse user,

        @Schema(description = "Estado actual del pedido",
                example = "CREATED",
                implementation = Order.Status.class)
        Order.Status status,

        @Schema(description = "Total del pedido",
                example = "159.95",
                implementation = BigDecimal.class)
        BigDecimal total,

        @Schema(description = "Items incluidos en el pedido")
        List<OrderItemResponse> items,

        @Schema(description = "Fecha y hora de creación del pedido",
                example = "2024-01-15T10:30:00")
        LocalDateTime createdAt,

        @Schema(description = "Fecha y hora de última actualización del pedido",
                example = "2024-01-15T10:30:00")
        LocalDateTime updatedAt
) {
    public static OrderResponse fromOrder(Order order) {
        return new OrderResponse(
                order.getId(),
                UserResponse.fromUser(order.getUser()),
                order.getStatus(),
                order.getTotal(),
                order.getItems() != null ?
                        order.getItems().stream()
                                .map(OrderItemResponse::fromOrderItem)
                                .collect(Collectors.toList()) :
                        new ArrayList<>(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}