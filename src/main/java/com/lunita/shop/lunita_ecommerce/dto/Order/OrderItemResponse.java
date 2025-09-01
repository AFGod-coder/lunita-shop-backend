package com.lunita.shop.lunita_ecommerce.dto.Order;

import com.lunita.shop.lunita_ecommerce.dto.Product.ProductResponse;
import com.lunita.shop.lunita_ecommerce.model.OrderItem;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta con información de un item del pedido")
public record OrderItemResponse(
        @Schema(description = "ID del item del pedido", example = "1")
        Long id,

        @Schema(description = "Información del producto")
        ProductResponse product,

        @Schema(description = "Cantidad del producto en el pedido", example = "2")
        Integer quantity,

        @Schema(description = "Precio unitario al momento de la compra",
                example = "29.99",
                implementation = BigDecimal.class)
        BigDecimal unitPrice,

        @Schema(description = "Subtotal del item (cantidad * precio unitario)",
                example = "59.98",
                implementation = BigDecimal.class)
        BigDecimal subtotal
) {
    public static OrderItemResponse fromOrderItem(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                ProductResponse.fromProduct(item.getProduct()),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }
}