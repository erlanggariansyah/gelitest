package com.geli.test.adapter.web.mapper;

import com.geli.test.adapter.web.dto.response.ItemResponse;
import com.geli.test.adapter.web.dto.response.VariantResponse;
import com.geli.test.domain.model.Item;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ItemResponseMapper {
    public ItemResponse toItemResponse(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                toVariantResponses(item.getVariants())
        );
    }

    private List<VariantResponse> toVariantResponses(List<com.geli.test.domain.model.Variant> variants) {
        return variants.stream()
                .map(this::toVariantResponse)
                .toList();
    }

    private VariantResponse toVariantResponse(com.geli.test.domain.model.Variant variant) {
        return new VariantResponse(
                variant.getSku(),
                variant.getColor(),
                variant.getSize(),
                variant.getPrice().amount(),
                variant.getStock()
        );
    }
}
