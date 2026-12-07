package ru.sorokin.tutorservice.ui.command;

import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.service.ScheduleService;
import ru.sorokin.tutorservice.ui.cli.ConsoleInput;
import ru.sorokin.tutorservice.ui.cli.ConsoleMenu;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ScheduleCommands {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ScheduleService schedule;
    private final ConsoleInput console;

    public ScheduleCommands(ScheduleService schedule, ConsoleInput console) {
        this.schedule = schedule;
        this.console = console;
    }

    public ConsoleMenu createMenu() {
        ConsoleMenu menu = new ConsoleMenu("Schedule", console);

        menu.addCommand(1, "Add availability slot", this::addSlot);
        menu.addCommand(2, "Show tutor schedule", this::showTutorSlots);
        menu.addCommand(3, "Show available slots", this::showAvailableSlots);

        return menu;
    }

    private void addSlot() {
        long tutorId = console.readLong("Tutor ID: ");

        LocalDateTime start = console.readDateTime(
                "Start time (yyyy-MM-dd HH:mm): "
        );

        LocalDateTime end = console.readDateTime(
                "End time (yyyy-MM-dd HH:mm): "
        );

        AvailabilitySlot slot = schedule.addSlot(tutorId, start, end);

        console.println("Slot added. ID: " + slot.getId());
    }

    private void showTutorSlots() {
        long tutorId = console.readLong("Tutor ID: ");

        printSlots(schedule.getTutorSlots(tutorId));
    }

    private void showAvailableSlots() {
        long tutorId = console.readLong("Tutor ID: ");

        printSlots(schedule.getAvailableSlots(tutorId));
    }

    private void printSlots(List<AvailabilitySlot> slots) {
        if (slots.isEmpty()) {
            console.println("No slots found");
            return;
        }

        for (AvailabilitySlot slot : slots) {
            console.println(
                    "ID: " + slot.getId()
                            + " | Start: " + slot.getStartTime().format(DATE_FORMAT)
                            + " | End: " + slot.getEndTime().format(DATE_FORMAT)
                            + " | Available: "
                            + (schedule.isSlotAvailable(slot.getId()) ? "Yes" : "No")
            );
        }
    }
}