package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.Subject;
import ru.sorokin.tutorservice.repository.SubjectRepository;

import java.util.List;

public class SubjectService {

    private final SubjectRepository subjectRepository;

    public SubjectService(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    public Subject addSubject(String name) {
        Subject subject = new Subject(subjectRepository.nextId(), name);

        if (subjectRepository.existsByNameIgnoreCase(subject.getName())) {
            throw new IllegalArgumentException("Subject already exists");
        }

        subjectRepository.save(subject);
        return subject;
    }

    public Subject getSubject(long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Subject not found: " + id));
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }
}
