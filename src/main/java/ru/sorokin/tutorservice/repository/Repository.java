package ru.sorokin.tutorservice.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T> {

    long nextId();

    void save(T entity);

    Optional<T> findById(long id);

    List<T> findAll();
}