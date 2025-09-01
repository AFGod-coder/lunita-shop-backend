package com.lunita.shop.lunita_ecommerce.exceptions;

public class EmailAlreadyExistsException extends BaseException {
    public EmailAlreadyExistsException(String email) {
        super("EMAIL_ALREADY_EXISTS",
                String.format("El email %s ya está registrado", email));
    }
}
