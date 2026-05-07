package com.geli.test.adapter.web.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record ItemRequest(
        @NotBlank(message = "Name must not be blank")
        String name,
        @NotBlank(message = "Description must not be blank")
        String description,
        @NotEmpty(message = "At least one variant is required")
        @Valid
        List<VariantRequest> variants
) {}
