package ru.sorokin.tutorservice;

import ru.sorokin.tutorservice.repository.memory.AvailabilitySlotInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.LessonInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.StudentInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.SubjectInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.TutorInMemoryRepository;
import ru.sorokin.tutorservice.service.AvailabilitySlotService;
import ru.sorokin.tutorservice.service.BookingService;
import ru.sorokin.tutorservice.service.CatalogService;
import ru.sorokin.tutorservice.service.LessonService;
import ru.sorokin.tutorservice.service.ScheduleService;
import ru.sorokin.tutorservice.service.StudentService;
import ru.sorokin.tutorservice.service.SubjectService;
import ru.sorokin.tutorservice.service.TutorService;
import ru.sorokin.tutorservice.ui.cli.ConsoleInput;
import ru.sorokin.tutorservice.ui.cli.ConsoleMenu;
import ru.sorokin.tutorservice.ui.command.CatalogCommands;
import ru.sorokin.tutorservice.ui.command.LessonCommands;
import ru.sorokin.tutorservice.ui.command.ScheduleCommands;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        var subjectService = new SubjectService(new SubjectInMemoryRepository());
        var studentService = new StudentService(new StudentInMemoryRepository());
        var tutorService = new TutorService(new TutorInMemoryRepository());
        var slotService = new AvailabilitySlotService(new AvailabilitySlotInMemoryRepository());
        var lessonService = new LessonService(new LessonInMemoryRepository());
        var catalogService = new CatalogService(subjectService, tutorService);
        var scheduleService = new ScheduleService(slotService, lessonService, tutorService);
        var bookingService = new BookingService(lessonService, studentService, subjectService,
                tutorService, slotService, scheduleService);

        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleInput console = new ConsoleInput(scanner, System.out);

            CatalogCommands catalogCommands =
                    new CatalogCommands(catalogService, studentService, subjectService, tutorService, console);

            ScheduleCommands scheduleCommands =
                    new ScheduleCommands(scheduleService, console);

            LessonCommands lessonCommands =
                    new LessonCommands(lessonService, bookingService, slotService, console);

            ConsoleMenu mainMenu = new ConsoleMenu("Tutor Service", console);

            mainMenu.addCommand(1, "Catalog",
                    catalogCommands.createMenu()::run);

            mainMenu.addCommand(2, "Schedule",
                    scheduleCommands.createMenu()::run);

            mainMenu.addCommand(3, "Lessons",
                    lessonCommands.createMenu()::run);

            mainMenu.run();

            console.println("Goodbye!");
        }
    }
}
