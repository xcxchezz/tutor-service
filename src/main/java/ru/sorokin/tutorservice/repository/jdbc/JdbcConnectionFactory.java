package ru.sorokin.tutorservice.repository.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class JdbcConnectionFactory {
    private final String url;
    private final String username;
    private final String password;

    public JdbcConnectionFactory(String url, String username, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Set TUTOR_DB_USER when TUTOR_DB_URL is configured");
        }
        if (password == null) {
            throw new IllegalArgumentException("Set TUTOR_DB_PASSWORD when TUTOR_DB_URL is configured");
        }
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public Connection open() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
