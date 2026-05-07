package com.geli.test.application.usecase.item;

import com.geli.test.application.dto.SellItemCommand;
import com.geli.test.domain.exception.ItemNotFoundException;
import com.geli.test.domain.model.Item;
import com.geli.test.domain.port.ItemRepositoryPort;
import com.geli.test.domain.service.StockValidationStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SellItemUseCase {
    private final ItemRepositoryPort itemRepository;
    private final StockValidationStrategy stockValidation;

    public void execute(String itemId, SellItemCommand command) {
        Item item = itemRepository
                .findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));

        stockValidation.validateForSale(item, command.variantSku(), command.quantity());

        item.sellVariant(command.variantSku(), command.quantity());

        itemRepository.save(item);
    }
}
