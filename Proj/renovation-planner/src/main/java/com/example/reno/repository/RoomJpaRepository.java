package com.example.reno.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.reno.entity.RoomEntity;

// ADAPTEE: repository-ul generat de Spring Data
public interface RoomJpaRepository extends JpaRepository<RoomEntity, Long> {
}
