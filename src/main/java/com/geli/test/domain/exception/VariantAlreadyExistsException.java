package com.geli.test.domain.exception;

public class VariantAlreadyExistsException extends RuntimeException {
    public VariantAlreadyExistsException(String sku) {
        super(String.format("Variant with SKU '%s' already exists", sku));
    }
}
