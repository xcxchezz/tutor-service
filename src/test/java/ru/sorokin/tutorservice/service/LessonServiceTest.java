package ru.sorokin.tutorservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.sorokin.tutorservice.domain.model.*;
import ru.sorokin.tutorservice.repository.memory.InMemoryRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LessonServiceTest {

    private CatalogService catalog;
    private ScheduleService schedule;
    private LessonService lessons;

    private Subject subject;
    private Student student;
    private Tutor tutor;
    private AvailabilitySlot slot;

    @BeforeEach
    void setUp() {
        var lessonRepository =
                new InMemoryRepository<Lesson>(Lesson::getId);

        catalog = new CatalogService(
                new InMemoryRepository<>(Subject::getId),
                new InMemoryRepository<>(Student::getId),
                new InMemoryRepository<>(Tutor::getId)
        );

        schedule = new ScheduleService(
                new InMemoryRepository<>(AvailabilitySlot::getId),
                lessonRepository,
                catalog
        );

        lessons = new LessonService(
                lessonRepository,
                catalog,
                schedule
        );

        subject = catalog.addSubject("Mathematics");
        student = catalog.addStudent("Ivan", "Ivanov");

        tutor = catalog.addTutor(
                "Anna",
                "Smirnova",
                Set.of(subject.getId()),
                new BigDecimal("1500"),
                5
        );

        LocalDateTime start = LocalDateTime.now().plusDays(1);

        slot = schedule.addSlot(
                tutor.getId(),
                start,
                start.plusHours(1)
        );
    }

    @Test
    void shouldBookLesson() {
        Lesson lesson = lessons.bookLesson(
                student.getId(), slot.getId(), subject.getId()
        );

        assertEquals(LessonStatus.PENDING, lesson.getStatus());
        assertEquals(new BigDecimal("1500"), lesson.getPrice());
        assertFalse(schedule.isSlotAvailable(slot.getId()));
    }

    @Test
    void shouldConfirmLesson() {
        Lesson lesson = lessons.bookLesson(
                student.getId(), slot.getId(), subject.getId()
        );

        lessons.confirmLesson(lesson.getId());

        assertEquals(
                LessonStatus.CONFIRMED,
                lessons.getLesson(lesson.getId()).getStatus()
        );
    }

    @Test
    void shouldReleaseSlotAfterCancellation() {
        Lesson lesson = lessons.bookLesson(
                student.getId(), slot.getId(), subject.getId()
        );

        lessons.cancelLesson(lesson.getId());

        assertTrue(schedule.isSlotAvailable(slot.getId()));
    }

    @Test
    void shouldPreventDoubleBooking() {
        lessons.bookLesson(
                student.getId(), slot.getId(), subject.getId()
        );

        assertThrows(IllegalStateException.class, () ->
                lessons.bookLesson(
                        student.getId(), slot.getId(), subject.getId()
                )
        );
    }

    @Test
    void shouldRejectOverlappingSlots() {
        assertThrows(IllegalArgumentException.class, () ->
                schedule.addSlot(
                        tutor.getId(),
                        slot.getStartTime().plusMinutes(30),
                        slot.getEndTime().plusMinutes(30)
                )
        );
    }

    @Test
    void shouldRejectUnsupportedSubject() {
        Subject physics = catalog.addSubject("Physics");

        assertThrows(IllegalArgumentException.class, () ->
                lessons.bookLesson(
                        student.getId(), slot.getId(), physics.getId()
                )
        );
    }
}