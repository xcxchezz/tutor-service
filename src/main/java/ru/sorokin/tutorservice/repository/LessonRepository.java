package ru.sorokin.tutorservice.repository;

import ru.sorokin.tutorservice.domain.model.Lesson;

import java.util.List;

public interface LessonRepository extends Repository<Lesson> {
    List<Lesson> findByStudentId(long studentId);

    List<Lesson> findBySlotId(long slotId);
}
