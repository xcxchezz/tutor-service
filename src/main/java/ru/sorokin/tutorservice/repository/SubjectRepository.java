package ru.sorokin.tutorservice.repository;

import ru.sorokin.tutorservice.domain.model.Subject;

public interface SubjectRepository extends Repository<Subject> {
    boolean existsByNameIgnoreCase(String name);
}
