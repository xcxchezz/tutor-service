package ru.sorokin.tutorservice.repository.memory;

import ru.sorokin.tutorservice.domain.model.Tutor;
import ru.sorokin.tutorservice.repository.TutorRepository;

import java.math.BigDecimal;
import java.util.List;

public final class TutorInMemoryRepository extends InMemoryRepository<Tutor>
        implements TutorRepository {

    public TutorInMemoryRepository() {
        super(Tutor::getId);
    }

    @Override
    public List<Tutor> findBySubjectAndMaxPrice(long subjectId, BigDecimal maxPrice) {
        return findAll().stream()
                .filter(tutor -> tutor.teachesSubject(subjectId))
                .filter(tutor -> tutor.getLessonPrice().compareTo(maxPrice) <= 0)
                .toList();
    }
}
