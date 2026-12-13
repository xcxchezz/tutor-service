package ru.sorokin.tutorservice.repository;

import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;

import java.util.List;

public interface AvailabilitySlotRepository extends Repository<AvailabilitySlot> {
    List<AvailabilitySlot> findByTutorId(long tutorId);
}
