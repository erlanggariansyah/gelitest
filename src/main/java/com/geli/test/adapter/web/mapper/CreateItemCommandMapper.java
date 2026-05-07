package com.geli.test.adapter.web.mapper;

import com.geli.test.adapter.web.dto.request.ItemRequest;
import com.geli.test.application.dto.CreateItemCommand;
import com.geli.test.application.dto.CreateVariantCommand;
import org.springframework.stereotype.Component;

@Component
public class CreateItemCommandMapper {
    public CreateItemCommand fromItemRequest(ItemRequest request) {
        return new CreateItemCommand(
                request.name(),
                request.description(),
                request.variants().stream()
                        .map(this::fromVariantRequest)
                        .toList()
        );
    }

    private CreateVariantCommand fromVariantRequest(com.geli.test.adapter.web.dto.request.VariantRequest request) {
        return new CreateVariantCommand(
                request.sku(),
                request.color(),
                request.size(),
                request.price(),
                request.stock()
        );
    }
}
