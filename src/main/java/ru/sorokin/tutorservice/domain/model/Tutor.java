package ru.sorokin.tutorservice.domain.model;

import java.math.BigDecimal;
import java.util.Set;

public class Tutor {

    private final long id;
    private final String firstName;
    private final String lastName;
    private final Set<Long> subjectIds;
    private final BigDecimal lessonPrice;
    private final int experienceYears;

    public Tutor(long id, String firstName, String lastName,
                 Set<Long> subjectIds, BigDecimal lessonPrice,
                 int experienceYears) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid tutor ID");
        }

        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name cannot be empty");
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name cannot be empty");
        }

        if (subjectIds == null || subjectIds.isEmpty()) {
            throw new IllegalArgumentException("Tutor must have at least one subject");
        }

        if (lessonPrice == null || lessonPrice.signum() <= 0) {
            throw new IllegalArgumentException("Lesson price must be positive");
        }

        if (experienceYears < 0) {
            throw new IllegalArgumentException("Experience cannot be negative");
        }

        this.id = id;
        this.firstName = firstName.trim();
        this.lastName = lastName.trim();
        this.subjectIds = Set.copyOf(subjectIds);
        this.lessonPrice = lessonPrice;
        this.experienceYears = experienceYears;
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

    public Set<Long> getSubjectIds() {
        return subjectIds;
    }

    public BigDecimal getLessonPrice() {
        return lessonPrice;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public boolean teachesSubject(long subjectId) {
        return subjectIds.contains(subjectId);
    }
}