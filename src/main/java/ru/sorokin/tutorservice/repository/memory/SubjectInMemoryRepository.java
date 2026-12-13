package ru.sorokin.tutorservice.repository.memory;

import ru.sorokin.tutorservice.domain.model.Subject;
import ru.sorokin.tutorservice.repository.SubjectRepository;

public final class SubjectInMemoryRepository extends InMemoryRepository<Subject>
        implements SubjectRepository {

    public SubjectInMemoryRepository() {
        super(Subject::getId);
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        return findAll().stream()
                .anyMatch(subject -> subject.getName().equalsIgnoreCase(name));
    }
}
