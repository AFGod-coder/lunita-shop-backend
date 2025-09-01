package com.lunita.shop.lunita_ecommerce.exceptions;

public class ResourceNotFoundException extends BaseException {
    public ResourceNotFoundException(String resourceName, Long id) {
        super("RESOURCE_NOT_FOUND",
                String.format("%s con ID %d no encontrado", resourceName, id));
    }

    public ResourceNotFoundException(String resourceName, String identifier) {
        super("RESOURCE_NOT_FOUND",
                String.format("%s con identificador %s no encontrado", resourceName, identifier));
    }
}
