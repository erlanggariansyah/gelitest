package com.geli.test.domain.model;

import com.geli.test.domain.exception.VariantAlreadyExistsException;
import com.geli.test.domain.exception.VariantNotFoundException;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Getter
public class Item {
    private final String id;
    private final String name;
    private final String description;
    private final List<Variant> variants;

    private Item(String id, String name, String description, List<Variant> variants) {
        validateName(name);

        this.id = id;
        this.name = name;
        this.description = description;
        this.variants = new ArrayList<>(variants);
    }

    public static Item create(String name, String description) {
        return new Item(
                UUID.randomUUID().toString(),
                name,
                description,
                new ArrayList<>()
        );
    }

    public static Item reconstruct(String id, String name, String description, List<Variant> variants) {
        return new Item(id, name, description, variants);
    }

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Item name cannot be empty"
            );
        }
    }

    public List<Variant> getVariants() {
        return Collections.unmodifiableList(variants);
    }

    public void addVariant(Variant variant) {
        boolean exists = variants
                .stream()
                .anyMatch(v -> v.getSku().equals(variant.getSku()));

        if (exists) {
            throw new VariantAlreadyExistsException(
                    variant.getSku()
            );
        }

        variants.add(variant);
    }

    public void sellVariant(String sku, int quantity) {
        getVariantBySku(sku).decreaseStock(quantity);
    }

    public void updateVariantStock(String sku, int quantity) {
        getVariantBySku(sku).updateStock(quantity);
    }

    public Variant getVariantBySku(String sku) {
        return variants.stream()
                .filter(v -> v.getSku().equals(sku))
                .findFirst()
                .orElseThrow(() ->
                        new VariantNotFoundException(
                                sku,
                                id
                        )
                );
    }
}
