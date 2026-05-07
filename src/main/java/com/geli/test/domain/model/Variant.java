package com.geli.test.domain.model;

import com.geli.test.domain.exception.OutOfStockException;
import com.geli.test.domain.valueobject.Money;
import lombok.Getter;

import java.util.UUID;

@Getter
public class Variant {
    private final String id;
    private final String sku;
    private final String color;
    private final String size;
    private final Money price;
    private int stock;

    private Variant(String id, String sku, String color, String size, Money price, int stock) {
        validateInvariants(sku, price, stock);

        this.id = id;
        this.sku = sku;
        this.color = color;
        this.size = size;
        this.price = price;
        this.stock = stock;
    }

    public static Variant create(String sku, String color, String size, Money price, int stock) {
        return new Variant(
                UUID.randomUUID().toString(),
                sku,
                color,
                size,
                price,
                stock
        );
    }

    public static Variant reconstruct(String id, String sku, String color, String size, Money price, int stock) {
        return new Variant(
                id,
                sku,
                color,
                size,
                price,
                stock
        );
    }

    private static void validateInvariants(String sku, Money price, int stock) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException(
                    "SKU cannot be empty"
            );
        }

        if (price == null) {
            throw new IllegalArgumentException(
                    "Price cannot be null"
            );
        }

        if (stock < 0) {
            throw new IllegalArgumentException(
                    "Stock cannot be negative"
            );
        }
    }

    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive"
            );
        }

        if (stock < quantity) {
            throw new OutOfStockException(
                    "Stock exceeded"
            );
        }

        stock -= quantity;
    }

    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive"
            );
        }

        stock += quantity;
    }

    public void updateStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Stock cannot be negative"
            );
        }

        stock = quantity;
    }

    public boolean hasSufficientStock(int quantity) {
        return stock >= quantity;
    }
}
