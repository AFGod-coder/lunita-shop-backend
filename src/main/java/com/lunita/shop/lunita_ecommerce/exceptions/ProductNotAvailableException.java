package com.lunita.shop.lunita_ecommerce.exceptions;

public class ProductNotAvailableException extends BaseException {
    public ProductNotAvailableException(Long productId) {
        super("PRODUCT_NOT_AVAILABLE",
                String.format("Producto con ID %d no está disponible", productId));
    }

    public ProductNotAvailableException(String productName) {
        super("PRODUCT_NOT_AVAILABLE",
                String.format("Producto %s no está disponible", productName));
    }
}