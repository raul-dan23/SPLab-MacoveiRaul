package com.example.reno.repository;

import org.springframework.stereotype.Repository;

import com.example.reno.entity.TaskEntity;

// ADAPTER pentru TaskEntity: service-ul il vede doar ca CrudRepository<TaskEntity, Long>
@Repository
public class TaskRepositoryAdapter extends JpaRepositoryAdapter<TaskEntity, Long> {

    public TaskRepositoryAdapter(TaskJpaRepository adaptee) {
        super(adaptee);
    }
}
