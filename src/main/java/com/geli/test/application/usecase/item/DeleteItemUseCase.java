package com.geli.test.application.usecase.item;

import com.geli.test.domain.exception.ItemNotFoundException;
import com.geli.test.domain.port.ItemRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DeleteItemUseCase {
    private final ItemRepositoryPort itemRepository;

    public void execute(String itemId) {
        itemRepository.findById(itemId).orElseThrow(() -> new ItemNotFoundException(itemId));
        itemRepository.deleteById(itemId);
    }
}
