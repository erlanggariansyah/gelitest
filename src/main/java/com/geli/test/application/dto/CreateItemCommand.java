package com.geli.test.application.dto;

import java.util.List;

public record CreateItemCommand(
        String name,
        String description,
        List<CreateVariantCommand> variants
) {}
