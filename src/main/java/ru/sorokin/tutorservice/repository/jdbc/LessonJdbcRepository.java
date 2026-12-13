package ru.sorokin.tutorservice.repository.jdbc;

import ru.sorokin.tutorservice.domain.model.Lesson;
import ru.sorokin.tutorservice.domain.model.LessonStatus;
import ru.sorokin.tutorservice.repository.LessonRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class LessonJdbcRepository implements LessonRepository {
    private static final String SELECT_LESSONS =
            "SELECT id, student_id, slot_id, subject_id, price, status FROM lessons";

    private final JdbcConnectionFactory connections;

    public LessonJdbcRepository(JdbcConnectionFactory connections) {
        this.connections = connections;
    }

    @Override
    public long nextId() {
        return JdbcIds.nextId(connections, "lessons");
    }

    @Override
    public void save(Lesson lesson) {
        String sql = """
                INSERT INTO lessons (id, student_id, slot_id, subject_id, price, status)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET student_id = EXCLUDED.student_id,
                                               slot_id = EXCLUDED.slot_id,
                                               subject_id = EXCLUDED.subject_id,
                                               price = EXCLUDED.price,
                                               status = EXCLUDED.status
                """;
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, lesson.getId());
            statement.setLong(2, lesson.getStudentId());
            statement.setLong(3, lesson.getSlotId());
            statement.setLong(4, lesson.getSubjectId());
            statement.setBigDecimal(5, lesson.getPrice());
            statement.setString(6, lesson.getStatus().name());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw writeFailure(e);
        }
    }

    @Override
    public void updateStatus(Lesson lesson, LessonStatus previousStatus) {
        String sql = "UPDATE lessons SET status = ? WHERE id = ? AND status = ?";
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, lesson.getStatus().name());
            statement.setLong(2, lesson.getId());
            statement.setString(3, previousStatus.name());
            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Lesson status changed. Refresh and retry");
            }
        } catch (SQLException e) {
            throw writeFailure(e);
        }
    }

    @Override
    public Optional<Lesson> findById(long id) {
        try (var connection = connections.open();
             var statement = connection.prepareStatement(SELECT_LESSONS + " WHERE id = ?")) {
            statement.setLong(1, id);
            try (var result = statement.executeQuery()) {
                return result.next() ? Optional.of(readLesson(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not find lesson: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Lesson> findAll() {
        try (var connection = connections.open();
             var statement = connection.prepareStatement(SELECT_LESSONS + " ORDER BY id");
             var result = statement.executeQuery()) {
            return readLessons(result);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not list lessons: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Lesson> findByStudentId(long studentId) {
        return findRelatedLessons(SELECT_LESSONS + " WHERE student_id = ? ORDER BY id", studentId);
    }

    @Override
    public List<Lesson> findBySlotId(long slotId) {
        return findRelatedLessons(SELECT_LESSONS + " WHERE slot_id = ? ORDER BY id", slotId);
    }

    private List<Lesson> findRelatedLessons(String sql, long id) {
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (var result = statement.executeQuery()) {
                return readLessons(result);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not list related lessons: " + e.getMessage(), e);
        }
    }

    private static List<Lesson> readLessons(ResultSet result) throws SQLException {
        var lessons = new ArrayList<Lesson>();
        while (result.next()) {
            lessons.add(readLesson(result));
        }
        return List.copyOf(lessons);
    }

    private static Lesson readLesson(ResultSet result) throws SQLException {
        return Lesson.restore(result.getLong("id"), result.getLong("student_id"),
                result.getLong("slot_id"), result.getLong("subject_id"), result.getBigDecimal("price"),
                LessonStatus.valueOf(result.getString("status")));
    }

    private static IllegalStateException writeFailure(SQLException e) {
        if ("23505".equals(e.getSQLState())) {
            return new IllegalStateException("Slot is unavailable", e);
        }
        return new IllegalStateException("Could not save lesson: " + e.getMessage(), e);
    }
}
