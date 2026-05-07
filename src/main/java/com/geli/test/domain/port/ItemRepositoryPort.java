package com.geli.test.domain.port;

import com.geli.test.domain.model.Item;
import java.util.List;
import java.util.Optional;

public interface ItemRepositoryPort {
    Item save(Item item);
    Optional<Item> findById(String id);
    List<Item> findAll();
    void deleteById(String id);
}
