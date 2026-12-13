package ru.sorokin.tutorservice.repository.jdbc;

import ru.sorokin.tutorservice.domain.model.Subject;
import ru.sorokin.tutorservice.repository.SubjectRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SubjectJdbcRepository implements SubjectRepository {
    private final JdbcConnectionFactory connections;

    public SubjectJdbcRepository(JdbcConnectionFactory connections) {
        this.connections = connections;
    }

    @Override
    public long nextId() {
        return JdbcIds.nextId(connections, "subjects");
    }

    @Override
    public void save(Subject subject) {
        String sql = """
                INSERT INTO subjects (id, name) VALUES (?, ?)
                ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name
                """;
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, subject.getId());
            statement.setString(2, subject.getName());
            statement.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Subject already exists", e);
            }
            throw new IllegalStateException("Could not save subject: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Subject> findById(long id) {
        String sql = "SELECT id, name FROM subjects WHERE id = ?";
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (var result = statement.executeQuery()) {
                return result.next() ? Optional.of(readSubject(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not find subject: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Subject> findAll() {
        String sql = "SELECT id, name FROM subjects ORDER BY id";
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql);
             var result = statement.executeQuery()) {
            var subjects = new ArrayList<Subject>();
            while (result.next()) {
                subjects.add(readSubject(result));
            }
            return List.copyOf(subjects);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not list subjects: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        String sql = "SELECT EXISTS (SELECT 1 FROM subjects WHERE lower(name) = lower(?))";
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (var result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalStateException("Subject lookup returned no result");
                }
                return result.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not check subject name: " + e.getMessage(), e);
        }
    }

    private static Subject readSubject(ResultSet result) throws SQLException {
        return new Subject(result.getLong("id"), result.getString("name"));
    }
}
