package com.geli.test.domain.constant;

public final class BusinessConstant {
    private BusinessConstant() {}
    public static final String OUT_OF_STOCK_MSG = "Insufficient stock for item '%s' (variant SKU: %s). Requested: %d, Available: %d";
    public static final String ITEM_NOT_FOUND_MSG = "Item not found with ID: %s";
    public static final String VARIANT_NOT_FOUND_MSG = "Variant not found with SKU: %s in item ID: %s";
}
