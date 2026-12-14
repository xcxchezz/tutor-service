package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.Tutor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public class CatalogService {

    private final SubjectService subjects;
    private final TutorService tutors;

    public CatalogService(SubjectService subjects, TutorService tutors) {
        this.subjects = subjects;
        this.tutors = tutors;
    }

    public Tutor addTutor(String firstName, String lastName,
                          Set<Long> subjectIds, BigDecimal lessonPrice,
                          int experienceYears) {
        validateSubjects(subjectIds);
        return tutors.addTutor(firstName, lastName, subjectIds, lessonPrice, experienceYears);
    }

    public Tutor updateTutor(long id, String firstName, String lastName,
                             Set<Long> subjectIds, BigDecimal lessonPrice,
                             int experienceYears) {
        validateSubjects(subjectIds);
        return tutors.updateTutor(id, firstName, lastName, subjectIds, lessonPrice, experienceYears);
    }

    public List<Tutor> searchTutors(long subjectId, BigDecimal maxPrice) {
        subjects.getSubject(subjectId);
        return tutors.searchTutors(subjectId, maxPrice);
    }

    private void validateSubjects(Set<Long> subjectIds) {
        if (subjectIds != null) {
            for (Long subjectId : subjectIds) {
                if (subjectId == null) {
                    throw new IllegalArgumentException("Invalid subject ID");
                }
                subjects.getSubject(subjectId);
            }
        }
    }
}
