package ru.sorokin.tutorservice.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Lesson {

    private final long id;
    private final long studentId;
    private final long slotId;
    private final long subjectId;
    private final BigDecimal price;

    private LessonStatus status;

    public Lesson(long id, long studentId, long slotId,
                  long subjectId, BigDecimal price) {
        this(id, studentId, slotId, subjectId, price, LessonStatus.PENDING);
    }

    public static Lesson restore(long id, long studentId, long slotId, long subjectId,
                                 BigDecimal price, LessonStatus status) {
        return new Lesson(id, studentId, slotId, subjectId, price, status);
    }

    private Lesson(long id, long studentId, long slotId, long subjectId,
                   BigDecimal price, LessonStatus status) {

        if (id <= 0 || studentId <= 0 || slotId <= 0 || subjectId <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Lesson price must be positive");
        }

        this.id = id;
        this.studentId = studentId;
        this.slotId = slotId;
        this.subjectId = subjectId;
        this.price = price;
        this.status = Objects.requireNonNull(status, "status");
    }

    public void confirm() {
        requireStatus(LessonStatus.PENDING);
        status = LessonStatus.CONFIRMED;
    }

    public void reject() {
        requireStatus(LessonStatus.PENDING);
        status = LessonStatus.REJECTED;
    }

    public void cancel() {
        if (status != LessonStatus.PENDING
                && status != LessonStatus.CONFIRMED) {
            throw new IllegalStateException("Lesson cannot be cancelled");
        }

        status = LessonStatus.CANCELLED;
    }

    public void complete() {
        requireStatus(LessonStatus.CONFIRMED);
        status = LessonStatus.COMPLETED;
    }

    private void requireStatus(LessonStatus expectedStatus) {
        if (status != expectedStatus) {
            throw new IllegalStateException("Invalid lesson status: " + status);
        }
    }

    public boolean occupiesSlot() {
        return status == LessonStatus.PENDING
                || status == LessonStatus.CONFIRMED
                || status == LessonStatus.COMPLETED;
    }

    public long getId() {
        return id;
    }

    public long getStudentId() {
        return studentId;
    }

    public long getSlotId() {
        return slotId;
    }

    public long getSubjectId() {
        return subjectId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public LessonStatus getStatus() {
        return status;
    }
}
