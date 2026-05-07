package com.geli.test.domain.service;

import com.geli.test.domain.model.Item;

public interface StockValidationStrategy {
    void validateForSale(Item item, String variantSku, int quantity);
}
