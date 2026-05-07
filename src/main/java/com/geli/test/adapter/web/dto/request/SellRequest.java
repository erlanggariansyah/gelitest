package com.geli.test.adapter.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record SellRequest(
        @NotBlank(message = "Variant SKU must not be blank")
        String variantSku,
        @Positive(message = "Quantity must be positive")
        int quantity
) {}
