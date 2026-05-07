package com.geli.test.adapter.persistence.implementation;

import com.geli.test.adapter.persistence.entity.ItemEntity;
import com.geli.test.adapter.persistence.mapper.ItemMapper;
import com.geli.test.adapter.persistence.repository.ItemJpaRepository;
import com.geli.test.domain.model.Item;
import com.geli.test.domain.port.ItemRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ItemRepositoryAdapter implements ItemRepositoryPort {
    private final ItemJpaRepository jpaRepository;
    private final ItemMapper mapper;

    @Override
    public Item save(Item item) {
        ItemEntity entity = jpaRepository
                .findById(item.getId())
                .orElseGet(ItemEntity::new);

        mapper.updateEntity(entity, item);

        ItemEntity saved = jpaRepository.save(entity);

        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Item> findById(String id) {
        return jpaRepository
                .findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Item> findAll() {
        return jpaRepository
                .findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    public void deleteById(String id) {
        jpaRepository.deleteById(id);
    }
}
