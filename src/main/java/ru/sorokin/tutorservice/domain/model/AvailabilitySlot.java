package ru.sorokin.tutorservice.domain.model;

import java.time.LocalDateTime;

public class AvailabilitySlot {

    private final long id;
    private final long tutorId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;

    public AvailabilitySlot(long id, long tutorId,
                            LocalDateTime startTime,
                            LocalDateTime endTime) {

        if (id <= 0 || tutorId <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Time cannot be empty");
        }

        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        this.id = id;
        this.tutorId = tutorId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public long getId() {
        return id;
    }

    public long getTutorId() {
        return tutorId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public boolean overlaps(AvailabilitySlot other) {
        return startTime.isBefore(other.endTime)
                && endTime.isAfter(other.startTime);
    }
}