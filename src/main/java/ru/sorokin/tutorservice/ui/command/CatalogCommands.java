package ru.sorokin.tutorservice.ui.command;

import ru.sorokin.tutorservice.domain.model.Student;
import ru.sorokin.tutorservice.domain.model.Subject;
import ru.sorokin.tutorservice.domain.model.Tutor;
import ru.sorokin.tutorservice.service.CatalogService;
import ru.sorokin.tutorservice.service.StudentService;
import ru.sorokin.tutorservice.service.SubjectService;
import ru.sorokin.tutorservice.service.TutorService;
import ru.sorokin.tutorservice.ui.cli.ConsoleInput;
import ru.sorokin.tutorservice.ui.cli.ConsoleMenu;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CatalogCommands {

    private final CatalogService catalog;
    private final StudentService students;
    private final SubjectService subjects;
    private final TutorService tutors;
    private final ConsoleInput console;

    public CatalogCommands(CatalogService catalog, StudentService students, SubjectService subjects,
                           TutorService tutors, ConsoleInput console) {
        this.catalog = catalog;
        this.students = students;
        this.subjects = subjects;
        this.tutors = tutors;
        this.console = console;
    }

    public ConsoleMenu createMenu() {
        ConsoleMenu menu = new ConsoleMenu("Catalog", console);

        menu.addCommand(1, "Add subject", this::addSubject);
        menu.addCommand(2, "Show subjects", this::showSubjects);
        menu.addCommand(3, "Add student", this::addStudent);
        menu.addCommand(4, "Show students", this::showStudents);
        menu.addCommand(5, "Add tutor", this::addTutor);
        menu.addCommand(6, "Update tutor", this::updateTutor);
        menu.addCommand(7, "Show tutors", this::showTutors);
        menu.addCommand(8, "Search tutors", this::searchTutors);

        return menu;
    }

    private void addSubject() {
        String name = console.readString("Subject name: ");

        Subject subject = subjects.addSubject(name);

        console.println("Subject added. ID: " + subject.getId());
    }

    private void showSubjects() {
        List<Subject> subjectList = subjects.getAllSubjects();

        if (subjectList.isEmpty()) {
            console.println("No subjects found");
            return;
        }

        for (Subject subject : subjectList) {
            console.println(subject.getId() + ". " + subject.getName());
        }
    }

    private void addStudent() {
        String firstName = console.readString("First name: ");
        String lastName = console.readString("Last name: ");

        Student student = students.addStudent(firstName, lastName);

        console.println("Student added. ID: " + student.getId());
    }

    private void showStudents() {
        List<Student> studentList = students.getAllStudents();

        if (studentList.isEmpty()) {
            console.println("No students found");
            return;
        }

        for (Student student : studentList) {
            console.println(student.getId() + ". "
                    + student.getFirstName() + " "
                    + student.getLastName());
        }
    }

    private void addTutor() {
        String firstName = console.readString("First name: ");
        String lastName = console.readString("Last name: ");
        Set<Long> subjectIds = readSubjectIds();
        BigDecimal price = console.readDecimal("Lesson price: ");
        int experience = console.readInt("Experience (years): ");

        Tutor tutor = catalog.addTutor(
                firstName, lastName, subjectIds, price, experience
        );

        console.println("Tutor added. ID: " + tutor.getId());
    }

    private void updateTutor() {
        long id = console.readLong("Tutor ID: ");

        tutors.getTutor(id);

        String firstName = console.readString("First name: ");
        String lastName = console.readString("Last name: ");
        Set<Long> subjectIds = readSubjectIds();
        BigDecimal price = console.readDecimal("Lesson price: ");
        int experience = console.readInt("Experience (years): ");

        catalog.updateTutor(
                id, firstName, lastName, subjectIds, price, experience
        );

        console.println("Tutor updated");
    }

    private void showTutors() {
        printTutors(tutors.getAllTutors());
    }

    private void searchTutors() {
        showSubjects();

        long subjectId = console.readLong("Subject ID: ");
        BigDecimal maxPrice = console.readDecimal("Maximum price: ");

        printTutors(catalog.searchTutors(subjectId, maxPrice));
    }

    private Set<Long> readSubjectIds() {
        showSubjects();

        String input = console.readString(
                "Subject IDs (comma-separated): "
        );

        Set<Long> ids = new LinkedHashSet<>();

        for (String value : input.split(",", -1)) {
            ids.add(Long.parseLong(value.trim()));
        }

        return ids;
    }

    private void printTutors(List<Tutor> tutors) {
        if (tutors.isEmpty()) {
            console.println("No tutors found");
            return;
        }

        for (Tutor tutor : tutors) {
            console.println(
                    tutor.getId() + ". "
                            + tutor.getFirstName() + " "
                            + tutor.getLastName()
                            + " | Subjects: " + tutor.getSubjectIds()
                            + " | Price: " + tutor.getLessonPrice()
                            + " | Experience: " + tutor.getExperienceYears()
            );
        }
    }
}
