package ru.sorokin.tutorservice.ui.cli;

import ru.sorokin.tutorservice.ui.command.Command;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public class ConsoleMenu {

    private final String title;
    private final ConsoleInput console;
    private final Map<Integer, MenuItem> items = new LinkedHashMap<>();

    public ConsoleMenu(String title, ConsoleInput console) {
        this.title = title;
        this.console = console;
    }

    public void addCommand(int number, String label, Command command) {
        if (number <= 0 || items.containsKey(number)) {
            throw new IllegalArgumentException("Invalid command number");
        }

        items.put(number, new MenuItem(label, command));
    }

    public void run() {
        while (true) {
            printMenu();

            try {
                int choice = console.readInt("Choose an option: ");

                if (choice == 0) {
                    return;
                }

                MenuItem item = items.get(choice);

                if (item == null) {
                    console.println("Unknown option");
                    continue;
                }

                item.command().execute();

            } catch (NoSuchElementException e) {
                return;
            } catch (IllegalArgumentException | IllegalStateException e) {
                console.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        console.println("\n=== " + title + " ===");

        items.forEach((number, item) ->
                console.println(number + ". " + item.label()));

        console.println("0. Back / Exit");
    }

    private record MenuItem(String label, Command command) {
    }
}