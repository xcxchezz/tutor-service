package ru.sorokin.tutorservice.repository.jdbc;

import java.sql.SQLException;

final class JdbcIds {
    private JdbcIds() {
    }

    static long nextId(JdbcConnectionFactory connections, String table) {
        String sql = "SELECT nextval(pg_get_serial_sequence(?, 'id'))";
        try (var connection = connections.open();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, table);
            try (var result = statement.executeQuery()) {
                if (!result.next() || result.getObject(1) == null) {
                    throw new IllegalStateException("No ID sequence found for " + table);
                }
                return result.getLong(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not allocate ID for " + table + ": " + e.getMessage(), e);
        }
    }
}
