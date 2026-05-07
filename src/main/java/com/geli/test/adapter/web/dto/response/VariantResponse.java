package com.geli.test.adapter.web.dto.response;

import java.math.BigDecimal;

public record VariantResponse(
        String sku,
        String color,
        String size,
        BigDecimal price,
        int stock
) {}
