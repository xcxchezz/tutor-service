package ru.sorokin.tutorservice;

import ru.sorokin.tutorservice.ui.cli.ConsoleInput;
import ru.sorokin.tutorservice.ui.cli.ConsoleMenu;
import ru.sorokin.tutorservice.ui.command.CatalogCommands;
import ru.sorokin.tutorservice.ui.command.LessonCommands;
import ru.sorokin.tutorservice.ui.command.ScheduleCommands;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        var services = ApplicationServices.fromEnvironment();

        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleInput console = new ConsoleInput(scanner, System.out);

            CatalogCommands catalogCommands =
                    new CatalogCommands(services.catalog(), services.students(), services.subjects(), services.tutors(), console);

            ScheduleCommands scheduleCommands =
                    new ScheduleCommands(services.schedule(), console);

            LessonCommands lessonCommands =
                    new LessonCommands(services.lessons(), services.bookings(), services.slots(), console);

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
