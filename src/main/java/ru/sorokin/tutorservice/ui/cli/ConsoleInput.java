package ru.sorokin.tutorservice.ui.cli;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

public class ConsoleInput {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    private final Scanner scanner;
    private final PrintStream output;

    public ConsoleInput(Scanner scanner, PrintStream output) {
        this.scanner = scanner;
        this.output = output;
    }

    public String readString(String prompt) {
        output.print(prompt);
        return scanner.nextLine().trim();
    }

    public long readLong(String prompt) {
        return Long.parseLong(readString(prompt));
    }

    public int readInt(String prompt) {
        return Integer.parseInt(readString(prompt));
    }

    public BigDecimal readDecimal(String prompt) {
        return new BigDecimal(readString(prompt));
    }

    public LocalDateTime readDateTime(String prompt) {
        try {
            return LocalDateTime.parse(readString(prompt), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Expected date format: yyyy-MM-dd HH:mm");
        }
    }

    public void println(String message) {
        output.println(message);
    }
}