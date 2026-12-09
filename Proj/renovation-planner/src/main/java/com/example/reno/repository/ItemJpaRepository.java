package com.example.reno.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.reno.entity.ItemEntity;

// ADAPTEE: repository-ul generat de Spring Data
public interface ItemJpaRepository extends JpaRepository<ItemEntity, Long> {
}
