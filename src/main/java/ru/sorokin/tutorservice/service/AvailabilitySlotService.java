package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.repository.AvailabilitySlotRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class AvailabilitySlotService {

    private final AvailabilitySlotRepository slotRepository;

    public AvailabilitySlotService(AvailabilitySlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    public AvailabilitySlot addSlot(long tutorId,
                                    LocalDateTime startTime,
                                    LocalDateTime endTime) {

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
        return slotRepository.findByTutorId(tutorId).stream()
                .sorted(Comparator.comparing(AvailabilitySlot::getStartTime))
                .toList();
    }
}
