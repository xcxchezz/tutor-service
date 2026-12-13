package ru.sorokin.tutorservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.sorokin.tutorservice.domain.model.*;
import ru.sorokin.tutorservice.repository.memory.AvailabilitySlotInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.LessonInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.StudentInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.SubjectInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.TutorInMemoryRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LessonServiceTest {

    private SubjectService subjectService;
    private BookingService bookingService;
    private ScheduleService schedule;
    private LessonService lessons;

    private Subject subject;
    private Student student;
    private Tutor tutor;
    private AvailabilitySlot slot;

    @BeforeEach
    void setUp() {
        subjectService = new SubjectService(new SubjectInMemoryRepository());
        var studentService = new StudentService(new StudentInMemoryRepository());
        var tutorService = new TutorService(new TutorInMemoryRepository());
        var slotService = new AvailabilitySlotService(new AvailabilitySlotInMemoryRepository());
        var lessonService = new LessonService(new LessonInMemoryRepository());
        var catalogService = new CatalogService(subjectService, tutorService);
        schedule = new ScheduleService(slotService, lessonService, tutorService);
        bookingService = new BookingService(lessonService, studentService, subjectService,
                tutorService, slotService, schedule);
        lessons = lessonService;

        subject = subjectService.addSubject("Mathematics");
        student = studentService.addStudent("Ivan", "Ivanov");

        tutor = catalogService.addTutor(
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
        Lesson lesson = bookingService.bookLesson(
                student.getId(), slot.getId(), subject.getId()
        );

        assertEquals(LessonStatus.PENDING, lesson.getStatus());
        assertEquals(new BigDecimal("1500"), lesson.getPrice());
        assertFalse(schedule.isSlotAvailable(slot.getId()));
    }

    @Test
    void shouldConfirmLesson() {
        Lesson lesson = bookingService.bookLesson(
                student.getId(), slot.getId(), subject.getId()
        );

        bookingService.confirmLesson(lesson.getId());

        assertEquals(
                LessonStatus.CONFIRMED,
                lessons.getLesson(lesson.getId()).getStatus()
        );
    }

    @Test
    void shouldReleaseSlotAfterCancellation() {
        Lesson lesson = bookingService.bookLesson(
                student.getId(), slot.getId(), subject.getId()
        );

        bookingService.cancelLesson(lesson.getId());

        assertTrue(schedule.isSlotAvailable(slot.getId()));
    }

    @Test
    void shouldPreventDoubleBooking() {
        bookingService.bookLesson(
                student.getId(), slot.getId(), subject.getId()
        );

        assertThrows(IllegalStateException.class, () ->
                bookingService.bookLesson(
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
        Subject physics = subjectService.addSubject("Physics");

        assertThrows(IllegalArgumentException.class, () ->
                bookingService.bookLesson(
                        student.getId(), slot.getId(), physics.getId()
                )
        );
    }
}
