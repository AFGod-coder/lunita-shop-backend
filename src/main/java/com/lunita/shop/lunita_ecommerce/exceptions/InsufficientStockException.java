package com.lunita.shop.lunita_ecommerce.exceptions;

public class InsufficientStockException extends BaseException {
    public InsufficientStockException(String productName) {
        super("INSUFFICIENT_STOCK",
                String.format("Stock insuficiente para el producto: %s", productName));
    }

    public InsufficientStockException(String productName, int requested, int available) {
        super("INSUFFICIENT_STOCK",
                String.format("Stock insuficiente para %s: solicitado %d, disponible %d",
                        productName, requested, available));
    }
}