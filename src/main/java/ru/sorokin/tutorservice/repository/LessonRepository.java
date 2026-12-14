package ru.sorokin.tutorservice.repository;

import ru.sorokin.tutorservice.domain.model.Lesson;
import ru.sorokin.tutorservice.domain.model.LessonStatus;

import java.util.List;

public interface LessonRepository extends Repository<Lesson> {
    default void updateStatus(Lesson lesson, LessonStatus previousStatus) {
        save(lesson);
    }

    List<Lesson> findByStudentId(long studentId);

    List<Lesson> findBySlotId(long slotId);
}
