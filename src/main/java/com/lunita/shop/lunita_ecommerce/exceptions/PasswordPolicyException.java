package com.lunita.shop.lunita_ecommerce.exceptions;

public class PasswordPolicyException extends BaseException {
    public PasswordPolicyException(String message) {
        super("PASSWORD_POLICY_ERROR", message);
    }

    public PasswordPolicyException(String requirement, String details) {
        super("PASSWORD_POLICY_ERROR",
                String.format("La contraseña no cumple con el requisito: %s. %s", requirement, details));
    }
}