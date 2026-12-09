package com.example.reno.repository;

import java.util.List;
import java.util.Optional;

// TARGET (Adapter): interfata de care depinde service-ul; nu mosteneste nimic din Spring Data
public interface CrudRepository<T, ID> {
    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean existsById(ID id);

    void deleteById(ID id);
}
