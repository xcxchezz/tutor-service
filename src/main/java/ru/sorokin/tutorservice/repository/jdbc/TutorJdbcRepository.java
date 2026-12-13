package ru.sorokin.tutorservice.repository.jdbc;

import ru.sorokin.tutorservice.domain.model.Tutor;
import ru.sorokin.tutorservice.repository.TutorRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class TutorJdbcRepository implements TutorRepository {
    private static final String SELECT_TUTORS = """
            SELECT t.id, t.first_name, t.last_name, t.lesson_price, t.experience_years,
                   ARRAY(SELECT ts.subject_id FROM tutor_subjects ts WHERE ts.tutor_id = t.id) AS subject_ids
            FROM tutors t
            """;

    private final JdbcConnectionFactory connections;

    public TutorJdbcRepository(JdbcConnectionFactory connections) {
        this.connections = connections;
    }

    @Override
    public long nextId() {
        return JdbcIds.nextId(connections, "tutors");
    }

    @Override
    public void save(Tutor tutor) {
        try (var connection = connections.open()) {
            connection.setAutoCommit(false);
            try {
                saveTutor(connection, tutor);
                replaceSubjects(connection, tutor);
                connection.commit();
            } catch (SQLException failure) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save tutor: " + e.getMessage(), e);
        }
    }

    private static void saveTutor(Connection connection, Tutor tutor) throws SQLException {
        String sql = """
                INSERT INTO tutors (id, first_name, last_name, lesson_price, experience_years)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET first_name = EXCLUDED.first_name,
                                               last_name = EXCLUDED.last_name,
                                               lesson_price = EXCLUDED.lesson_price,
                                               experience_years = EXCLUDED.experience_years
                """;
        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, tutor.getId());
            statement.setString(2, tutor.getFirstName());
            statement.setString(3, tutor.getLastName());
            statement.setBigDecimal(4, tutor.getLessonPrice());
            statement.setInt(5, tutor.getExperienceYears());
            statement.executeUpdate();
        }
    }

    private static void replaceSubjects(Connection connection, Tutor tutor) throws SQLException {
        try (var statement = connection.prepareStatement("DELETE FROM tutor_subjects WHERE tutor_id = ?")) {
            statement.setLong(1, tutor.getId());
            statement.executeUpdate();
        }
        String sql = "INSERT INTO tutor_subjects (tutor_id, subject_id) VALUES (?, ?)";
        try (var statement = connection.prepareStatement(sql)) {
            for (long subjectId : tutor.getSubjectIds()) {
                statement.setLong(1, tutor.getId());
                statement.setLong(2, subjectId);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    @Override
    public Optional<Tutor> findById(long id) {
        try (var connection = connections.open();
             var statement = connection.prepareStatement(SELECT_TUTORS + "WHERE t.id = ?")) {
            statement.setLong(1, id);
            try (var result = statement.executeQuery()) {
                return result.next() ? Optional.of(readTutor(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not find tutor: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Tutor> findAll() {
        try (var connection = connections.open();
             var statement = connection.prepareStatement(SELECT_TUTORS + "ORDER BY t.id");
             var result = statement.executeQuery()) {
            return readTutors(result);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not list tutors: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Tutor> findBySubjectAndMaxPrice(long subjectId, BigDecimal maxPrice) {
        String sql = SELECT_TUTORS + """
                WHERE EXISTS (
                    SELECT 1 FROM tutor_subjects ts
                    WHERE ts.tutor_id = t.id AND ts.subject_id = ?
                ) AND t.lesson_price <= ?
                ORDER BY t.id
                """;
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, subjectId);
            statement.setBigDecimal(2, maxPrice);
            try (var result = statement.executeQuery()) {
                return readTutors(result);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not search tutors: " + e.getMessage(), e);
        }
    }

    private static List<Tutor> readTutors(ResultSet result) throws SQLException {
        var tutors = new ArrayList<Tutor>();
        while (result.next()) {
            tutors.add(readTutor(result));
        }
        return List.copyOf(tutors);
    }

    private static Tutor readTutor(ResultSet result) throws SQLException {
        var subjectIds = result.getArray("subject_ids");
        try {
            return new Tutor(result.getLong("id"), result.getString("first_name"),
                    result.getString("last_name"), Set.of((Long[]) subjectIds.getArray()),
                    result.getBigDecimal("lesson_price"), result.getInt("experience_years"));
        } finally {
            subjectIds.free();
        }
    }
}
