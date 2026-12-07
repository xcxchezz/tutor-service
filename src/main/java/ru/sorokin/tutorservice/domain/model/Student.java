package ru.sorokin.tutorservice.domain.model;

public class Student {

    private final long id;
    private final String firstName;
    private final String lastName;

    public Student(long id, String firstName, String lastName) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid student ID");
        }

        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name cannot be empty");
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name cannot be empty");
        }

        this.id = id;
        this.firstName = firstName.trim();
        this.lastName = lastName.trim();
    }

    public long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}