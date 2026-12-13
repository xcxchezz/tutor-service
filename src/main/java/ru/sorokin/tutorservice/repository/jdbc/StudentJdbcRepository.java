package ru.sorokin.tutorservice.repository.jdbc;

import ru.sorokin.tutorservice.domain.model.Student;
import ru.sorokin.tutorservice.repository.StudentRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class StudentJdbcRepository implements StudentRepository {
    private final JdbcConnectionFactory connections;

    public StudentJdbcRepository(JdbcConnectionFactory connections) {
        this.connections = connections;
    }

    @Override
    public long nextId() {
        return JdbcIds.nextId(connections, "students");
    }

    @Override
    public void save(Student student) {
        String sql = """
                INSERT INTO students (id, first_name, last_name) VALUES (?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET first_name = EXCLUDED.first_name,
                                               last_name = EXCLUDED.last_name
                """;
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, student.getId());
            statement.setString(2, student.getFirstName());
            statement.setString(3, student.getLastName());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save student: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Student> findById(long id) {
        String sql = "SELECT id, first_name, last_name FROM students WHERE id = ?";
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (var result = statement.executeQuery()) {
                return result.next() ? Optional.of(readStudent(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not find student: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = "SELECT id, first_name, last_name FROM students ORDER BY id";
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql);
             var result = statement.executeQuery()) {
            var students = new ArrayList<Student>();
            while (result.next()) {
                students.add(readStudent(result));
            }
            return List.copyOf(students);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not list students: " + e.getMessage(), e);
        }
    }

    private static Student readStudent(ResultSet result) throws SQLException {
        return new Student(result.getLong("id"), result.getString("first_name"),
                result.getString("last_name"));
    }
}
