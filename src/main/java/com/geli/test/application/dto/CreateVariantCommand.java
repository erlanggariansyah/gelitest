package com.geli.test.application.dto;

import java.math.BigDecimal;

public record CreateVariantCommand(
        String sku,
        String color,
        String size,
        BigDecimal price,
        int stock
) {}
