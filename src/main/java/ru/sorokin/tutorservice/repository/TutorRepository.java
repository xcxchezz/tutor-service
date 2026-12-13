package ru.sorokin.tutorservice.repository;

import ru.sorokin.tutorservice.domain.model.Tutor;

import java.math.BigDecimal;
import java.util.List;

public interface TutorRepository extends Repository<Tutor> {
    List<Tutor> findBySubjectAndMaxPrice(long subjectId, BigDecimal maxPrice);
}
