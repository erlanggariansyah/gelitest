package com.geli.test.application.usecase.item;

import com.geli.test.application.dto.CreateItemCommand;
import com.geli.test.domain.model.Item;
import com.geli.test.domain.model.Variant;
import com.geli.test.domain.port.ItemRepositoryPort;
import com.geli.test.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateItemUseCase {
    private final ItemRepositoryPort itemRepository;

    public String execute(CreateItemCommand command) {
        Item item = Item.create(
                command.name(),
                command.description()
        );

        command.variants().forEach(variantCmd -> {
            Variant variant = Variant.create(
                    variantCmd.sku(),
                    variantCmd.color(),
                    variantCmd.size(),
                    new Money(variantCmd.price()),
                    variantCmd.stock()
            );

            item.addVariant(variant);
        });

        Item saved = itemRepository.save(item);
        return saved.getId();
    }
}
