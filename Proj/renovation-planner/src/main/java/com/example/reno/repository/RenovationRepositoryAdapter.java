package com.example.reno.repository;

import org.springframework.stereotype.Repository;

import com.example.reno.entity.RenovationEntity;

// ADAPTER pentru RenovationEntity: service-ul il vede doar ca CrudRepository<RenovationEntity, Long>
@Repository
public class RenovationRepositoryAdapter extends JpaRepositoryAdapter<RenovationEntity, Long> {

    public RenovationRepositoryAdapter(RenovationJpaRepository adaptee) {
        super(adaptee);
    }
}
