package ru.sorokin.tutorservice.repository.jdbc;

import ru.sorokin.tutorservice.domain.model.AvailabilitySlot;
import ru.sorokin.tutorservice.repository.AvailabilitySlotRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class AvailabilitySlotJdbcRepository implements AvailabilitySlotRepository {
    private static final String SELECT_SLOTS =
            "SELECT id, tutor_id, start_time, end_time FROM availability_slots";

    private final JdbcConnectionFactory connections;

    public AvailabilitySlotJdbcRepository(JdbcConnectionFactory connections) {
        this.connections = connections;
    }

    @Override
    public long nextId() {
        return JdbcIds.nextId(connections, "availability_slots");
    }

    @Override
    public void save(AvailabilitySlot slot) {
        String sql = """
                INSERT INTO availability_slots (id, tutor_id, start_time, end_time) VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET tutor_id = EXCLUDED.tutor_id,
                                               start_time = EXCLUDED.start_time,
                                               end_time = EXCLUDED.end_time
                """;
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, slot.getId());
            statement.setLong(2, slot.getTutorId());
            statement.setObject(3, slot.getStartTime());
            statement.setObject(4, slot.getEndTime());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save availability slot: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<AvailabilitySlot> findById(long id) {
        try (var connection = connections.open();
             var statement = connection.prepareStatement(SELECT_SLOTS + " WHERE id = ?")) {
            statement.setLong(1, id);
            try (var result = statement.executeQuery()) {
                return result.next() ? Optional.of(readSlot(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not find availability slot: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AvailabilitySlot> findAll() {
        try (var connection = connections.open();
             var statement = connection.prepareStatement(SELECT_SLOTS + " ORDER BY id");
             var result = statement.executeQuery()) {
            return readSlots(result);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not list availability slots: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AvailabilitySlot> findByTutorId(long tutorId) {
        try (var connection = connections.open();
             var statement = connection.prepareStatement(SELECT_SLOTS + " WHERE tutor_id = ? ORDER BY id")) {
            statement.setLong(1, tutorId);
            try (var result = statement.executeQuery()) {
                return readSlots(result);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not list tutor slots: " + e.getMessage(), e);
        }
    }

    private static List<AvailabilitySlot> readSlots(ResultSet result) throws SQLException {
        var slots = new ArrayList<AvailabilitySlot>();
        while (result.next()) {
            slots.add(readSlot(result));
        }
        return List.copyOf(slots);
    }

    private static AvailabilitySlot readSlot(ResultSet result) throws SQLException {
        return new AvailabilitySlot(result.getLong("id"), result.getLong("tutor_id"),
                result.getObject("start_time", LocalDateTime.class),
                result.getObject("end_time", LocalDateTime.class));
    }
}
