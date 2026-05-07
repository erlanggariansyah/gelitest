package com.geli.test.adapter.persistence.repository;

import com.geli.test.adapter.persistence.entity.ItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemJpaRepository extends JpaRepository<ItemEntity, String> {
}
