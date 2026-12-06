package ru.sorokin.tutorservice.repository.memory;

import ru.sorokin.tutorservice.repository.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.ToLongFunction;

public class InMemoryRepository<T> implements Repository<T> {

    private final Map<Long, T> storage = new LinkedHashMap<>();
    private final ToLongFunction<T> idExtractor;

    private long sequence = 0;

    public InMemoryRepository(ToLongFunction<T> idExtractor) {
        this.idExtractor = idExtractor;
    }

    @Override
    public long nextId() {
        return ++sequence;
    }

    @Override
    public void save(T entity) {
        long id = idExtractor.applyAsLong(entity);
        storage.put(id, entity);
        sequence = Math.max(sequence, id);
    }

    @Override
    public Optional<T> findById(long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(storage.values());
    }
}