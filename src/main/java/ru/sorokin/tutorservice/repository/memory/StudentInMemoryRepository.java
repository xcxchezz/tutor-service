package ru.sorokin.tutorservice.repository.memory;

import ru.sorokin.tutorservice.domain.model.Student;
import ru.sorokin.tutorservice.repository.StudentRepository;

public final class StudentInMemoryRepository extends InMemoryRepository<Student>
        implements StudentRepository {

    public StudentInMemoryRepository() {
        super(Student::getId);
    }
}
