package com.example.reno.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

// ADAPTER generic: implementeaza Target-ul (CrudRepository) si delega catre ADAPTEE (un JpaRepository)
public class JpaRepositoryAdapter<T, ID> implements CrudRepository<T, ID> {
    private final JpaRepository<T, ID> adaptee;

    public JpaRepositoryAdapter(JpaRepository<T, ID> adaptee) {
        this.adaptee = adaptee;
    }

    @Override
    public T save(T entity) {
        return adaptee.save(entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        return adaptee.findById(id);
    }

    @Override
    public List<T> findAll() {
        return adaptee.findAll();
    }

    @Override
    public boolean existsById(ID id) {
        return adaptee.existsById(id);
    }

    @Override
    public void deleteById(ID id) {
        adaptee.deleteById(id);
    }
}
