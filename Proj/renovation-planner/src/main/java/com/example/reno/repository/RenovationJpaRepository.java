package com.example.reno.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.reno.entity.RenovationEntity;

// ADAPTEE: repository-ul generat de Spring Data
public interface RenovationJpaRepository extends JpaRepository<RenovationEntity, Long> {
}
