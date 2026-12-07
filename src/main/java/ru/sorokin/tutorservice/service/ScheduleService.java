package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.domain.model.Lesson;
import ru.sorokin.tutorservice.repository.Repository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class ScheduleService {

    private final Repository<AvailabilitySlot> slotRepository;
    private final Repository<Lesson> lessonRepository;
    private final CatalogService catalogService;

    public ScheduleService(
            Repository<AvailabilitySlot> slotRepository,
            Repository<Lesson> lessonRepository,
            CatalogService catalogService) {

        this.slotRepository = slotRepository;
        this.lessonRepository = lessonRepository;
        this.catalogService = catalogService;
    }

    public AvailabilitySlot addSlot(long tutorId,
                                    LocalDateTime startTime,
                                    LocalDateTime endTime) {

        catalogService.getTutor(tutorId);

        AvailabilitySlot slot = new AvailabilitySlot(
                slotRepository.nextId(),
                tutorId,
                startTime,
                endTime
        );

        if (!startTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Slot must start in the future");
        }

        boolean overlaps = getTutorSlots(tutorId).stream()
                .anyMatch(existing -> existing.overlaps(slot));

        if (overlaps) {
            throw new IllegalArgumentException(
                    "Slot overlaps with an existing slot");
        }

        slotRepository.save(slot);
        return slot;
    }

    public AvailabilitySlot getSlot(long id) {
        return slotRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Slot not found: " + id));
    }

    public List<AvailabilitySlot> getTutorSlots(long tutorId) {
        catalogService.getTutor(tutorId);

        return slotRepository.findAll().stream()
                .filter(slot -> slot.getTutorId() == tutorId)
                .sorted(Comparator.comparing(AvailabilitySlot::getStartTime))
                .toList();
    }

    public List<AvailabilitySlot> getAvailableSlots(long tutorId) {
        LocalDateTime now = LocalDateTime.now();

        return getTutorSlots(tutorId).stream()
                .filter(slot -> slot.getStartTime().isAfter(now))
                .filter(slot -> isSlotAvailable(slot.getId()))
                .toList();
    }

    public boolean isSlotAvailable(long slotId) {
        AvailabilitySlot slot = getSlot(slotId);

        if (!slot.getStartTime().isAfter(LocalDateTime.now())) {
            return false;
        }

        return lessonRepository.findAll().stream()
                .noneMatch(lesson ->
                        lesson.getSlotId() == slotId
                                && lesson.occupiesSlot());
    }
}