package com.geli.test.adapter.persistence.mapper;

import com.geli.test.adapter.persistence.entity.ItemEntity;
import com.geli.test.adapter.persistence.entity.VariantEntity;
import com.geli.test.domain.model.Item;
import com.geli.test.domain.model.Variant;
import com.geli.test.domain.valueobject.Money;
import org.springframework.stereotype.Component;

@Component
public class ItemMapper {
    public Item toDomain(ItemEntity entity) {
        var variants = entity.getVariants()
                .stream()
                .map(this::variantToDomain)
                .toList();

        return Item.reconstruct(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                variants
        );
    }

    public void updateEntity(ItemEntity entity, Item domain) {
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());

        for (Variant domainVariant : domain.getVariants()) {
            VariantEntity existingVariant = entity.getVariants()
                    .stream()
                    .filter(v -> v.getId().equals(domainVariant.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        VariantEntity newVariant = new VariantEntity();

                        newVariant.setId(domainVariant.getId());
                        newVariant.setItem(entity);

                        entity.getVariants().add(newVariant);

                        return newVariant;
                    });

            existingVariant.setSku(domainVariant.getSku());
            existingVariant.setColor(domainVariant.getColor());
            existingVariant.setSize(domainVariant.getSize());
            existingVariant.setPriceAmount(
                    domainVariant.getPrice().amount()
            );

            existingVariant.setStock(domainVariant.getStock());
        }
    }

    private Variant variantToDomain(VariantEntity entity) {
        return Variant.reconstruct(
                entity.getId(),
                entity.getSku(),
                entity.getColor(),
                entity.getSize(),
                new Money(entity.getPriceAmount()),
                entity.getStock()
        );
    }
}