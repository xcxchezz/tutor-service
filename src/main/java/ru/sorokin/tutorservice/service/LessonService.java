package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.Lesson;
import ru.sorokin.tutorservice.repository.LessonRepository;

import java.math.BigDecimal;
import java.util.List;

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
        Lesson lesson = getLesson(id);
        lesson.confirm();
        lessonRepository.save(lesson);
    }

    public void rejectLesson(long id) {
        Lesson lesson = getLesson(id);
        lesson.reject();
        lessonRepository.save(lesson);
    }

    public void cancelLesson(long id) {
        Lesson lesson = getLesson(id);
        lesson.cancel();
        lessonRepository.save(lesson);
    }

    public void completeLesson(long id) {
        Lesson lesson = getLesson(id);
        lesson.complete();
        lessonRepository.save(lesson);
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
