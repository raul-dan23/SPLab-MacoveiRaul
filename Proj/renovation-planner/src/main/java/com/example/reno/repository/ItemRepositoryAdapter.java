package com.example.reno.repository;

import org.springframework.stereotype.Repository;

import com.example.reno.entity.ItemEntity;

// ADAPTER pentru ItemEntity: service-ul il vede doar ca CrudRepository<ItemEntity, Long>
@Repository
public class ItemRepositoryAdapter extends JpaRepositoryAdapter<ItemEntity, Long> {

    public ItemRepositoryAdapter(ItemJpaRepository adaptee) {
        super(adaptee);
    }
}
