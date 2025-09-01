package com.lunita.shop.lunita_ecommerce.exceptions;

public class ProductOperationException extends BaseException {
    public ProductOperationException(String message) {
        super("PRODUCT_OPERATION_ERROR", message);
    }

    public ProductOperationException(String errorCode, String message) {
        super(errorCode, message);
    }
}