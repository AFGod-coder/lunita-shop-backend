package com.lunita.shop.lunita_ecommerce.exceptions;

public class UserOperationException extends BaseException {
    public UserOperationException(String message) {
        super("CUSTOMER_OPERATION_ERROR", message);
    }

    public UserOperationException(String operation, String reason) {
        super("CUSTOMER_OPERATION_ERROR",
                String.format("No se puede %s: %s", operation, reason));
    }
}