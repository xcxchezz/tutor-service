package ru.sorokin.tutorservice.repository.memory;

import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.repository.AvailabilitySlotRepository;

import java.util.List;

public final class AvailabilitySlotInMemoryRepository extends InMemoryRepository<AvailabilitySlot>
        implements AvailabilitySlotRepository {

    public AvailabilitySlotInMemoryRepository() {
        super(AvailabilitySlot::getId);
    }

    @Override
    public List<AvailabilitySlot> findByTutorId(long tutorId) {
        return findAll().stream()
                .filter(slot -> slot.getTutorId() == tutorId)
                .toList();
    }
}
