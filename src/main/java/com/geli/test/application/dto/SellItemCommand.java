package com.geli.test.application.dto;

public record SellItemCommand(
        String variantSku,
        int quantity
) {}
