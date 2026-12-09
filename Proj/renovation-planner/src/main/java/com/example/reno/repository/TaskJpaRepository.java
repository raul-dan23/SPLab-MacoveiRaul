package com.example.reno.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.reno.entity.TaskEntity;

// ADAPTEE: repository-ul generat de Spring Data
public interface TaskJpaRepository extends JpaRepository<TaskEntity, Long> {
}
