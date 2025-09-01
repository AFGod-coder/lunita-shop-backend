package com.lunita.shop.lunita_ecommerce.exceptions;

public class ValidationException extends BaseException {
    public ValidationException(String message) {
        super("VALIDATION_ERROR", message);
    }

    public ValidationException(String field, String message) {
        super("VALIDATION_ERROR",
                String.format("Campo %s: %s", field, message));
    }
}