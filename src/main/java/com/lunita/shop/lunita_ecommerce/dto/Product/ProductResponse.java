package com.lunita.shop.lunita_ecommerce.dto.Product;

import com.lunita.shop.lunita_ecommerce.model.Product;
import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO para devolver información de un producto")
public record ProductResponse(
        @Schema(description = "ID único del producto", example = "1")
        Long id,

        @Schema(description = "Nombre del producto",
                example = "Camiseta Premium de Algodón")
        String name,

        @Schema(description = "Descripción detallada del producto",
                example = "Camiseta 100% algodón, disponible en múltiples colores")
        String description,

        @Schema(description = "Precio del producto",
                example = "29.99",
                implementation = BigDecimal.class)
        BigDecimal price,

        @Schema(description = "Cantidad disponible en stock", example = "50")
        Integer stock,

        @Schema(description = "Categoría del producto",
                example = "ROPA",
                allowableValues = {"ROPA", "ELECTRONICA", "HOGAR", "DEPORTES", "LIBROS"})
        String category,

        @Schema(description = "Indica si el producto está activo y disponible para venta",
                example = "true")
        boolean active
) {
    public static ProductResponse fromProduct(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCategory(),
                product.getActive()
        );
    }
}