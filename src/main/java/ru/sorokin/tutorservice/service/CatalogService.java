package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.Student;
import ru.sorokin.tutorservice.domain.model.Subject;
import ru.sorokin.tutorservice.domain.model.Tutor;
import ru.sorokin.tutorservice.repository.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public class CatalogService {

    private final Repository<Subject> subjectRepository;
    private final Repository<Student> studentRepository;
    private final Repository<Tutor> tutorRepository;

    public CatalogService(
            Repository<Subject> subjectRepository,
            Repository<Student> studentRepository,
            Repository<Tutor> tutorRepository) {

        this.subjectRepository = subjectRepository;
        this.studentRepository = studentRepository;
        this.tutorRepository = tutorRepository;
    }

    public Subject addSubject(String name) {
        Subject subject = new Subject(subjectRepository.nextId(), name);

        boolean exists = subjectRepository.findAll().stream()
                .anyMatch(existing ->
                        existing.getName().equalsIgnoreCase(subject.getName()));

        if (exists) {
            throw new IllegalArgumentException("Subject already exists");
        }

        subjectRepository.save(subject);
        return subject;
    }

    public Student addStudent(String firstName, String lastName) {
        Student student = new Student(
                studentRepository.nextId(),
                firstName,
                lastName
        );

        studentRepository.save(student);
        return student;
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

        validateSubjects(tutor.getSubjectIds());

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

        validateSubjects(tutor.getSubjectIds());

        tutorRepository.save(tutor);
        return tutor;
    }

    public Subject getSubject(long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Subject not found: " + id));
    }

    public Student getStudent(long id) {
        return studentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found: " + id));
    }

    public Tutor getTutor(long id) {
        return tutorRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Tutor not found: " + id));
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Tutor> getAllTutors() {
        return tutorRepository.findAll();
    }

    public List<Tutor> searchTutors(long subjectId, BigDecimal maxPrice) {
        getSubject(subjectId);

        if (maxPrice == null || maxPrice.signum() <= 0) {
            throw new IllegalArgumentException("Maximum price must be positive");
        }

        return tutorRepository.findAll().stream()
                .filter(tutor -> tutor.teachesSubject(subjectId))
                .filter(tutor ->
                        tutor.getLessonPrice().compareTo(maxPrice) <= 0)
                .toList();
    }

    private void validateSubjects(Set<Long> subjectIds) {
        for (Long subjectId : subjectIds) {
            getSubject(subjectId);
        }
    }
}