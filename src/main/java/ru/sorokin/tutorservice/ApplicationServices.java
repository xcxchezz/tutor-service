package ru.sorokin.tutorservice;

import ru.sorokin.tutorservice.repository.jdbc.AvailabilitySlotJdbcRepository;
import ru.sorokin.tutorservice.repository.jdbc.JdbcConnectionFactory;
import ru.sorokin.tutorservice.repository.jdbc.LessonJdbcRepository;
import ru.sorokin.tutorservice.repository.jdbc.StudentJdbcRepository;
import ru.sorokin.tutorservice.repository.jdbc.SubjectJdbcRepository;
import ru.sorokin.tutorservice.repository.jdbc.TutorJdbcRepository;
import ru.sorokin.tutorservice.repository.memory.AvailabilitySlotInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.LessonInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.StudentInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.SubjectInMemoryRepository;
import ru.sorokin.tutorservice.repository.memory.TutorInMemoryRepository;
import ru.sorokin.tutorservice.service.AvailabilitySlotService;
import ru.sorokin.tutorservice.service.BookingService;
import ru.sorokin.tutorservice.service.CatalogService;
import ru.sorokin.tutorservice.service.LessonService;
import ru.sorokin.tutorservice.service.ScheduleService;
import ru.sorokin.tutorservice.service.StudentService;
import ru.sorokin.tutorservice.service.SubjectService;
import ru.sorokin.tutorservice.service.TutorService;

import java.sql.SQLException;

public record ApplicationServices(SubjectService subjects, StudentService students, TutorService tutors,
                                  AvailabilitySlotService slots, LessonService lessons, CatalogService catalog,
                                  ScheduleService schedule, BookingService bookings) {

    public static ApplicationServices fromEnvironment() {
        var connections = configuredDatabase();
        var subjectService = new SubjectService(connections == null
                ? new SubjectInMemoryRepository() : new SubjectJdbcRepository(connections));
        var studentService = new StudentService(connections == null
                ? new StudentInMemoryRepository() : new StudentJdbcRepository(connections));
        var tutorService = new TutorService(connections == null
                ? new TutorInMemoryRepository() : new TutorJdbcRepository(connections));
        var slotService = new AvailabilitySlotService(connections == null
                ? new AvailabilitySlotInMemoryRepository() : new AvailabilitySlotJdbcRepository(connections));
        var lessonService = new LessonService(connections == null
                ? new LessonInMemoryRepository() : new LessonJdbcRepository(connections));
        var catalogService = new CatalogService(subjectService, tutorService);
        var scheduleService = new ScheduleService(slotService, lessonService, tutorService);
        var bookingService = new BookingService(lessonService, studentService, subjectService,
                tutorService, slotService, scheduleService);
        return new ApplicationServices(subjectService, studentService, tutorService, slotService,
                lessonService, catalogService, scheduleService, bookingService);
    }

    private static JdbcConnectionFactory configuredDatabase() {
        String storage = System.getenv().getOrDefault("TUTOR_STORAGE", "postgresql");
        if ("memory".equals(storage)) {
            System.out.println("Tutor Service storage: in-memory. Data is discarded on exit.");
            return null;
        }
        if (!"postgresql".equals(storage)) {
            throw new IllegalArgumentException("TUTOR_STORAGE must be postgresql or memory");
        }

        String url = System.getenv("TUTOR_DB_URL");
        if (url == null || url.isBlank()) {
            throw new IllegalStateException(
                    "TUTOR_DB_URL is missing. Configure PostgreSQL as described in README.md "
                            + "or use run-web.ps1 on Windows.");
        }

        var connections = new JdbcConnectionFactory(
                url, System.getenv("TUTOR_DB_USER"), System.getenv("TUTOR_DB_PASSWORD"));
        try (var connection = connections.open();
             var statement = connection.createStatement();
             var schema = statement.executeQuery("""
                     SELECT to_regclass('students') IS NOT NULL
                        AND to_regclass('tutors') IS NOT NULL
                        AND to_regclass('subjects') IS NOT NULL
                        AND to_regclass('tutor_subjects') IS NOT NULL
                        AND to_regclass('availability_slots') IS NOT NULL
                        AND to_regclass('lessons') IS NOT NULL
                     """)) {
            schema.next();
            if (!schema.getBoolean(1)) {
                throw new IllegalStateException("Tutor Service tables are missing in PostgreSQL database "
                        + connection.getCatalog() + ". Check TUTOR_DB_URL and the database schema.");
            }
            System.out.println("Tutor Service storage: PostgreSQL (" + connection.getCatalog() + ")");
        } catch (SQLException e) {
            throw new IllegalStateException("PostgreSQL check failed. Verify the service is running "
                    + "and check TUTOR_DB_URL, TUTOR_DB_USER, and TUTOR_DB_PASSWORD.", e);
        }
        return connections;
    }
}
