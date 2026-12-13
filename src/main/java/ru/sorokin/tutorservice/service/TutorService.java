package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.Tutor;
import ru.sorokin.tutorservice.repository.TutorRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public class TutorService {

    private final TutorRepository tutorRepository;

    public TutorService(TutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    public Tutor addTutor(String firstName, String lastName,
                          Set<Long> subjectIds, BigDecimal lessonPrice,
                          int experienceYears) {

        Tutor tutor = new Tutor(
                tutorRepository.nextId(),
                firstName,
                lastName,
                subjectIds,
                lessonPrice,
                experienceYears
        );

        tutorRepository.save(tutor);
        return tutor;
    }

    public Tutor updateTutor(long id, String firstName, String lastName,
                             Set<Long> subjectIds, BigDecimal lessonPrice,
                             int experienceYears) {

        getTutor(id);

        Tutor tutor = new Tutor(
                id,
                firstName,
                lastName,
                subjectIds,
                lessonPrice,
                experienceYears
        );

        tutorRepository.save(tutor);
        return tutor;
    }

    public Tutor getTutor(long id) {
        return tutorRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Tutor not found: " + id));
    }

    public List<Tutor> getAllTutors() {
        return tutorRepository.findAll();
    }

    public List<Tutor> searchTutors(long subjectId, BigDecimal maxPrice) {
        if (maxPrice == null || maxPrice.signum() <= 0) {
            throw new IllegalArgumentException("Maximum price must be positive");
        }

        return tutorRepository.findBySubjectAndMaxPrice(subjectId, maxPrice);
    }
}
