package ru.sorokin.tutorservice.service;

import ru.sorokin.tutorservice.domain.model.Student;
import ru.sorokin.tutorservice.repository.StudentRepository;

import java.util.List;

public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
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

    public Student getStudent(long id) {
        return studentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found: " + id));
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
}
