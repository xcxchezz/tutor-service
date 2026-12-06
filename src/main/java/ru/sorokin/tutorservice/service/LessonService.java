package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.domain.model.Lesson;
import ru.sorokin.tutorservice.domain.model.Tutor;
import ru.sorokin.tutorservice.repository.Repository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class LessonService {

    private final Repository<Lesson> lessonRepository;
    private final CatalogService catalogService;
    private final ScheduleService scheduleService;

    public LessonService(
            Repository<Lesson> lessonRepository,
            CatalogService catalogService,
            ScheduleService scheduleService) {

        this.lessonRepository = lessonRepository;
        this.catalogService = catalogService;
        this.scheduleService = scheduleService;
    }

    public Lesson bookLesson(long studentId, long slotId, long subjectId) {
        catalogService.getStudent(studentId);
        catalogService.getSubject(subjectId);

        AvailabilitySlot slot = scheduleService.getSlot(slotId);
        Tutor tutor = catalogService.getTutor(slot.getTutorId());

        if (!tutor.teachesSubject(subjectId)) {
            throw new IllegalArgumentException(
                    "Tutor does not teach this subject");
        }

        if (!scheduleService.isSlotAvailable(slotId)) {
            throw new IllegalStateException("Slot is unavailable");
        }

        if (hasScheduleConflict(studentId, slot)) {
            throw new IllegalStateException(
                    "Student already has a lesson at this time");
        }

        Lesson lesson = new Lesson(
                lessonRepository.nextId(),
                studentId,
                slotId,
                subjectId,
                tutor.getLessonPrice()
        );

        lessonRepository.save(lesson);
        return lesson;
    }

    public void confirmLesson(long lessonId) {
        Lesson lesson = getLesson(lessonId);

        ensureLessonHasNotStarted(lesson);

        lesson.confirm();
        lessonRepository.save(lesson);
    }

    public void rejectLesson(long lessonId) {
        Lesson lesson = getLesson(lessonId);

        lesson.reject();
        lessonRepository.save(lesson);
    }

    public void cancelLesson(long lessonId) {
        Lesson lesson = getLesson(lessonId);

        ensureLessonHasNotStarted(lesson);

        lesson.cancel();
        lessonRepository.save(lesson);
    }

    public void completeLesson(long lessonId) {
        Lesson lesson = getLesson(lessonId);
        AvailabilitySlot slot = scheduleService.getSlot(lesson.getSlotId());

        if (LocalDateTime.now().isBefore(slot.getEndTime())) {
            throw new IllegalStateException("Lesson has not ended yet");
        }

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

    public List<Lesson> getStudentLessons(long studentId) {
        catalogService.getStudent(studentId);

        return lessonRepository.findAll().stream()
                .filter(lesson -> lesson.getStudentId() == studentId)
                .sorted(Comparator.comparing(lesson ->
                        scheduleService.getSlot(lesson.getSlotId())
                                .getStartTime()))
                .toList();
    }

    public List<Lesson> getTutorLessons(long tutorId) {
        catalogService.getTutor(tutorId);

        return lessonRepository.findAll().stream()
                .filter(lesson ->
                        scheduleService.getSlot(lesson.getSlotId())
                                .getTutorId() == tutorId)
                .sorted(Comparator.comparing(lesson ->
                        scheduleService.getSlot(lesson.getSlotId())
                                .getStartTime()))
                .toList();
    }

    private boolean hasScheduleConflict(long studentId,
                                        AvailabilitySlot requestedSlot) {

        return getStudentLessons(studentId).stream()
                .filter(Lesson::occupiesSlot)
                .map(lesson ->
                        scheduleService.getSlot(lesson.getSlotId()))
                .anyMatch(existingSlot ->
                        existingSlot.overlaps(requestedSlot));
    }

    private void ensureLessonHasNotStarted(Lesson lesson) {
        AvailabilitySlot slot = scheduleService.getSlot(lesson.getSlotId());

        if (!LocalDateTime.now().isBefore(slot.getStartTime())) {
            throw new IllegalStateException("Lesson has already started");
        }
    }
}