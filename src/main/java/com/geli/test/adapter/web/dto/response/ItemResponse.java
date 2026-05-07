package com.geli.test.adapter.web.dto.response;

import java.util.List;

public record ItemResponse(
        String id,
        String name,
        String description,
        List<VariantResponse> variants
) {}
