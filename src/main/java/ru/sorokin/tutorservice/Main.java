package ru.sorokin.tutorservice;

import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.domain.model.Lesson;
import ru.sorokin.tutorservice.domain.model.Student;
import ru.sorokin.tutorservice.domain.model.Subject;
import ru.sorokin.tutorservice.domain.model.Tutor;
import ru.sorokin.tutorservice.repository.Repository;
import ru.sorokin.tutorservice.repository.memory.InMemoryRepository;
import ru.sorokin.tutorservice.service.CatalogService;
import ru.sorokin.tutorservice.service.LessonService;
import ru.sorokin.tutorservice.service.ScheduleService;
import ru.sorokin.tutorservice.ui.cli.ConsoleInput;
import ru.sorokin.tutorservice.ui.cli.ConsoleMenu;
import ru.sorokin.tutorservice.ui.command.CatalogCommands;
import ru.sorokin.tutorservice.ui.command.LessonCommands;
import ru.sorokin.tutorservice.ui.command.ScheduleCommands;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Repository<Subject> subjectRepository =
                new InMemoryRepository<>(Subject::getId);

        Repository<Student> studentRepository =
                new InMemoryRepository<>(Student::getId);

        Repository<Tutor> tutorRepository =
                new InMemoryRepository<>(Tutor::getId);

        Repository<AvailabilitySlot> slotRepository =
                new InMemoryRepository<>(AvailabilitySlot::getId);

        Repository<Lesson> lessonRepository =
                new InMemoryRepository<>(Lesson::getId);

        CatalogService catalogService = new CatalogService(
                subjectRepository,
                studentRepository,
                tutorRepository
        );

        ScheduleService scheduleService = new ScheduleService(
                slotRepository,
                lessonRepository,
                catalogService
        );

        LessonService lessonService = new LessonService(
                lessonRepository,
                catalogService,
                scheduleService
        );

        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleInput console = new ConsoleInput(scanner, System.out);

            CatalogCommands catalogCommands =
                    new CatalogCommands(catalogService, console);

            ScheduleCommands scheduleCommands =
                    new ScheduleCommands(scheduleService, console);

            LessonCommands lessonCommands =
                    new LessonCommands(lessonService, scheduleService, console);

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