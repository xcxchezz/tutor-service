package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.Lesson;
import ru.sorokin.tutorservice.repository.LessonRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Consumer;

public class LessonService {

    private final LessonRepository lessonRepository;

    public LessonService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public Lesson createLesson(long studentId, long slotId, long subjectId, BigDecimal price) {
        Lesson lesson = new Lesson(lessonRepository.nextId(), studentId, slotId, subjectId, price);
        lessonRepository.save(lesson);
        return lesson;
    }

    public void confirmLesson(long id) {
        changeStatus(id, Lesson::confirm);
    }

    public void rejectLesson(long id) {
        changeStatus(id, Lesson::reject);
    }

    public void cancelLesson(long id) {
        changeStatus(id, Lesson::cancel);
    }

    public void completeLesson(long id) {
        changeStatus(id, Lesson::complete);
    }

    private void changeStatus(long id, Consumer<Lesson> transition) {
        Lesson lesson = getLesson(id);
        var previousStatus = lesson.getStatus();
        transition.accept(lesson);
        lessonRepository.updateStatus(lesson, previousStatus);
    }

    public Lesson getLesson(long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Lesson not found: " + id));
    }

    public List<Lesson> getAllLessons() {
        return lessonRepository.findAll();
    }

    public List<Lesson> getLessonsForStudent(long studentId) {
        return lessonRepository.findByStudentId(studentId);
    }

    public List<Lesson> getLessonsForSlot(long slotId) {
        return lessonRepository.findBySlotId(slotId);
    }
}
