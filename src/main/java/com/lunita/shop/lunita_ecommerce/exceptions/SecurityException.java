package com.lunita.shop.lunita_ecommerce.exceptions;

public class SecurityException extends BaseException {
    public SecurityException(String message) {
        super("SECURITY_ERROR", message);
    }

    public SecurityException(String errorCode, String message) {
        super(errorCode, message);
    }
}