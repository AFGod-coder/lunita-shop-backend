package com.lunita.shop.lunita_ecommerce.exceptions;

public class InvalidStatusTransitionException extends BaseException {
    public InvalidStatusTransitionException(String currentStatus, String newStatus) {
        super("INVALID_STATUS_TRANSITION",
                String.format("No se puede cambiar el estado de %s a %s", currentStatus, newStatus));
    }

    public InvalidStatusTransitionException(String message) {
        super("INVALID_STATUS_TRANSITION", message);
    }
}
