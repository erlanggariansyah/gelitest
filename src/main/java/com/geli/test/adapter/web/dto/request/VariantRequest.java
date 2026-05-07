package com.geli.test.adapter.web.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record VariantRequest(
        @NotBlank(message = "SKU must not be blank")
        String sku,
        @NotBlank(message = "Color must not be blank")
        String color,
        @NotBlank(message = "Size must not be blank")
        String size,
        @NotNull(message = "Price must not be null")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than zero")
        BigDecimal price,
        @PositiveOrZero(message = "Stock must be zero or positive")
        int stock
) {}
