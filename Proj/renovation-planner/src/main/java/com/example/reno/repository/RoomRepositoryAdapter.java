package com.example.reno.repository;

import org.springframework.stereotype.Repository;

import com.example.reno.entity.RoomEntity;

// ADAPTER pentru RoomEntity: service-ul il vede doar ca CrudRepository<RoomEntity, Long>
@Repository
public class RoomRepositoryAdapter extends JpaRepositoryAdapter<RoomEntity, Long> {

    public RoomRepositoryAdapter(RoomJpaRepository adaptee) {
        super(adaptee);
    }
}
