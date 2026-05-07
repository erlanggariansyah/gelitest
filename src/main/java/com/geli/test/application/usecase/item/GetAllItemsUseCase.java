package com.geli.test.application.usecase.item;

import com.geli.test.domain.model.Item;
import com.geli.test.domain.port.ItemRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetAllItemsUseCase {
    private final ItemRepositoryPort itemRepository;

    public List<Item> execute() {
        return itemRepository.findAll();
    }
}
