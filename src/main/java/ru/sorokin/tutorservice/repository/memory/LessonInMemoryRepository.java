package ru.sorokin.tutorservice.repository.memory;

import ru.sorokin.tutorservice.domain.model.Lesson;
import ru.sorokin.tutorservice.repository.LessonRepository;

import java.util.List;

public final class LessonInMemoryRepository extends InMemoryRepository<Lesson>
        implements LessonRepository {

    public LessonInMemoryRepository() {
        super(Lesson::getId);
    }

    @Override
    public List<Lesson> findByStudentId(long studentId) {
        return findAll().stream()
                .filter(lesson -> lesson.getStudentId() == studentId)
                .toList();
    }

    @Override
    public List<Lesson> findBySlotId(long slotId) {
        return findAll().stream()
                .filter(lesson -> lesson.getSlotId() == slotId)
                .toList();
    }
}
