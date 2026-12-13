package ru.sorokin.tutorservice.ui.command;

import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.domain.model.Lesson;
import ru.sorokin.tutorservice.service.LessonService;
import ru.sorokin.tutorservice.service.AvailabilitySlotService;
import ru.sorokin.tutorservice.service.BookingService;
import ru.sorokin.tutorservice.ui.cli.ConsoleInput;
import ru.sorokin.tutorservice.ui.cli.ConsoleMenu;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class LessonCommands {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final LessonService lessons;
    private final BookingService bookings;
    private final AvailabilitySlotService slots;
    private final ConsoleInput console;

    public LessonCommands(
            LessonService lessons,
            BookingService bookings,
            AvailabilitySlotService slots,
            ConsoleInput console) {

        this.lessons = lessons;
        this.bookings = bookings;
        this.slots = slots;
        this.console = console;
    }

    public ConsoleMenu createMenu() {
        ConsoleMenu menu = new ConsoleMenu("Lessons", console);

        menu.addCommand(1, "Book lesson", this::bookLesson);
        menu.addCommand(2, "Confirm lesson", this::confirmLesson);
        menu.addCommand(3, "Reject lesson", this::rejectLesson);
        menu.addCommand(4, "Cancel lesson", this::cancelLesson);
        menu.addCommand(5, "Complete lesson", this::completeLesson);
        menu.addCommand(6, "Show all lessons", this::showAllLessons);
        menu.addCommand(7, "Show student lessons", this::showStudentLessons);
        menu.addCommand(8, "Show tutor lessons", this::showTutorLessons);

        return menu;
    }

    private void bookLesson() {
        long studentId = console.readLong("Student ID: ");
        long slotId = console.readLong("Slot ID: ");
        long subjectId = console.readLong("Subject ID: ");

        Lesson lesson = bookings.bookLesson(studentId, slotId, subjectId);

        console.println("Lesson booked. ID: " + lesson.getId());
        console.println("Price: " + lesson.getPrice());
        console.println("Status: " + lesson.getStatus());
    }

    private void confirmLesson() {
        long id = console.readLong("Lesson ID: ");

        bookings.confirmLesson(id);

        console.println("Lesson confirmed");
    }

    private void rejectLesson() {
        long id = console.readLong("Lesson ID: ");

        bookings.rejectLesson(id);

        console.println("Lesson rejected");
    }

    private void cancelLesson() {
        long id = console.readLong("Lesson ID: ");

        bookings.cancelLesson(id);

        console.println("Lesson cancelled");
    }

    private void completeLesson() {
        long id = console.readLong("Lesson ID: ");

        bookings.completeLesson(id);

        console.println("Lesson completed");
    }

    private void showAllLessons() {
        printLessons(lessons.getAllLessons());
    }

    private void showStudentLessons() {
        long studentId = console.readLong("Student ID: ");

        printLessons(bookings.getStudentLessons(studentId));
    }

    private void showTutorLessons() {
        long tutorId = console.readLong("Tutor ID: ");

        printLessons(bookings.getTutorLessons(tutorId));
    }

    private void printLessons(List<Lesson> lessonList) {
        if (lessonList.isEmpty()) {
            console.println("No lessons found");
            return;
        }

        for (Lesson lesson : lessonList) {
            AvailabilitySlot slot = slots.getSlot(lesson.getSlotId());

            console.println(
                    "ID: " + lesson.getId()
                            + " | Student: " + lesson.getStudentId()
                            + " | Tutor: " + slot.getTutorId()
                            + " | Subject: " + lesson.getSubjectId()
                            + " | Start: " + slot.getStartTime().format(DATE_FORMAT)
                            + " | End: " + slot.getEndTime().format(DATE_FORMAT)
                            + " | Price: " + lesson.getPrice()
                            + " | Status: " + lesson.getStatus()
            );
        }
    }
}
