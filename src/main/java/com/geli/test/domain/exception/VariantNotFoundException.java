package com.geli.test.domain.exception;

import com.geli.test.domain.constant.BusinessConstant;

public class VariantNotFoundException extends RuntimeException {
    public VariantNotFoundException(String sku, String itemId) {
        super(String.format(BusinessConstant.VARIANT_NOT_FOUND_MSG, sku, itemId));
    }
}
