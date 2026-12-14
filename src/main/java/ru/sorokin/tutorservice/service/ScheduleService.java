package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.domain.model.Lesson;

import java.time.LocalDateTime;
import java.util.List;

public class ScheduleService {

    private final AvailabilitySlotService slots;
    private final LessonService lessons;
    private final TutorService tutors;

    public ScheduleService(AvailabilitySlotService slots, LessonService lessons,
                           TutorService tutors) {
        this.slots = slots;
        this.lessons = lessons;
        this.tutors = tutors;
    }

    public AvailabilitySlot addSlot(long tutorId, LocalDateTime startTime, LocalDateTime endTime) {
        tutors.getTutor(tutorId);
        return slots.addSlot(tutorId, startTime, endTime);
    }

    public List<AvailabilitySlot> getTutorSlots(long tutorId) {
        tutors.getTutor(tutorId);
        return slots.getTutorSlots(tutorId);
    }

    public List<AvailabilitySlot> getAvailableSlots(long tutorId) {
        return getTutorSlots(tutorId).stream()
                .filter(this::isSlotAvailable)
                .toList();
    }

    public boolean isSlotAvailable(long slotId) {
        return isSlotAvailable(slots.getSlot(slotId));
    }

    private boolean isSlotAvailable(AvailabilitySlot slot) {
        return slot.getStartTime().isAfter(LocalDateTime.now())
                && lessons.getLessonsForSlot(slot.getId()).stream().noneMatch(Lesson::occupiesSlot);
    }
}
