package com.geli.test.domain.service;

import com.geli.test.domain.exception.OutOfStockException;
import com.geli.test.domain.model.Item;
import com.geli.test.domain.model.Variant;
import org.springframework.stereotype.Component;

@Component
public class StrictStockValidation implements StockValidationStrategy {
    @Override
    public void validateForSale(Item item, String variantSku, int quantity) {
        Variant variant = item.getVariantBySku(variantSku);
        if (variant == null)
            throw new com.geli.test.domain.exception.VariantNotFoundException(variantSku, item.getId());

        if (!variant.hasSufficientStock(quantity)) {
            throw new OutOfStockException(
                    String.format(
                            "Insufficient stock for variant '%s'. Requested: %d, Available: %d",
                            variantSku, quantity, variant.getStock()
                    )
            );
        }
    }
}
