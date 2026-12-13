package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.domain.model.Lesson;
import ru.sorokin.tutorservice.domain.model.Tutor;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class BookingService {

    private final LessonService lessons;
    private final StudentService students;
    private final SubjectService subjects;
    private final TutorService tutors;
    private final AvailabilitySlotService slots;
    private final ScheduleService schedule;

    public BookingService(LessonService lessons, StudentService students, SubjectService subjects,
                          TutorService tutors, AvailabilitySlotService slots, ScheduleService schedule) {
        this.lessons = lessons;
        this.students = students;
        this.subjects = subjects;
        this.tutors = tutors;
        this.slots = slots;
        this.schedule = schedule;
    }

    public Lesson bookLesson(long studentId, long slotId, long subjectId) {
        students.getStudent(studentId);
        subjects.getSubject(subjectId);

        AvailabilitySlot slot = slots.getSlot(slotId);
        Tutor tutor = tutors.getTutor(slot.getTutorId());

        if (!tutor.teachesSubject(subjectId)) {
            throw new IllegalArgumentException(
                    "Tutor does not teach this subject");
        }

        if (!schedule.isSlotAvailable(slotId)) {
            throw new IllegalStateException("Slot is unavailable");
        }

        if (hasScheduleConflict(studentId, slot)) {
            throw new IllegalStateException(
                    "Student already has a lesson at this time");
        }

        return lessons.createLesson(studentId, slotId, subjectId, tutor.getLessonPrice());
    }

    public void confirmLesson(long lessonId) {
        Lesson lesson = lessons.getLesson(lessonId);

        ensureLessonHasNotStarted(lesson);

        lessons.confirmLesson(lessonId);
    }

    public void rejectLesson(long lessonId) {
        lessons.rejectLesson(lessonId);
    }

    public void cancelLesson(long lessonId) {
        Lesson lesson = lessons.getLesson(lessonId);

        ensureLessonHasNotStarted(lesson);

        lessons.cancelLesson(lessonId);
    }

    public void completeLesson(long lessonId) {
        Lesson lesson = lessons.getLesson(lessonId);
        AvailabilitySlot slot = slots.getSlot(lesson.getSlotId());

        if (LocalDateTime.now().isBefore(slot.getEndTime())) {
            throw new IllegalStateException("Lesson has not ended yet");
        }

        lessons.completeLesson(lessonId);
    }

    public List<Lesson> getStudentLessons(long studentId) {
        students.getStudent(studentId);

        return lessons.getLessonsForStudent(studentId).stream()
                .sorted(Comparator.comparing(lesson ->
                        slots.getSlot(lesson.getSlotId())
                                .getStartTime()))
                .toList();
    }

    public List<Lesson> getTutorLessons(long tutorId) {
        tutors.getTutor(tutorId);

        return lessons.getAllLessons().stream()
                .filter(lesson ->
                        slots.getSlot(lesson.getSlotId())
                                .getTutorId() == tutorId)
                .sorted(Comparator.comparing(lesson ->
                        slots.getSlot(lesson.getSlotId())
                                .getStartTime()))
                .toList();
    }

    private boolean hasScheduleConflict(long studentId,
                                        AvailabilitySlot requestedSlot) {

        return lessons.getLessonsForStudent(studentId).stream()
                .filter(Lesson::occupiesSlot)
                .map(lesson ->
                        slots.getSlot(lesson.getSlotId()))
                .anyMatch(existingSlot ->
                        existingSlot.overlaps(requestedSlot));
    }

    private void ensureLessonHasNotStarted(Lesson lesson) {
        AvailabilitySlot slot = slots.getSlot(lesson.getSlotId());

        if (!LocalDateTime.now().isBefore(slot.getStartTime())) {
            throw new IllegalStateException("Lesson has already started");
        }
    }
}
