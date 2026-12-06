package ru.sorokin.tutorservice.domain.model;

public class Subject {

    private final long id;
    private final String name;

    public Subject(long id, String name) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid subject ID");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Subject name cannot be empty");
        }

        this.id = id;
        this.name = name.trim();
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}