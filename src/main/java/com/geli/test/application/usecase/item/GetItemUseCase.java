package com.geli.test.application.usecase.item;

import com.geli.test.domain.exception.ItemNotFoundException;
import com.geli.test.domain.model.Item;
import com.geli.test.domain.port.ItemRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetItemUseCase {
    private final ItemRepositoryPort itemRepository;

    public Item execute(String itemId) {
        return itemRepository
                .findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
    }
}
