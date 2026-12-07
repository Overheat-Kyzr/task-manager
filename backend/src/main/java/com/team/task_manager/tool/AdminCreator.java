package com.team.task_manager.tool;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public final class AdminCreator {
    private AdminCreator() {
    }

    public static void main(
            String[] args
    ) {
        try {
            String username = environment("ADMIN_USERNAME", "");
            String password = environment("ADMIN_PASSWORD", "");
            validateCredentials(username, password);

            String passwordHash = new BCryptPasswordEncoder().encode(password);
            String url = "jdbc:postgresql://" + environment("DB_HOST", "localhost") + ":"
                    + environment("DB_PORT", "5432") + "/" + environment("DB_NAME", "task_manager");

            try (Connection connection = DriverManager.getConnection(
                    url, environment("DB_USERNAME", "task_manager"),
                    environment("DB_PASSWORD", "task_manager")
            )) {
                long id = createAdmin(connection, username, passwordHash);
                System.out.println("Администратор создан, ID: " + id);
            }
        } catch (IllegalArgumentException exception) {
            System.err.println(exception.getMessage());
            System.exit(1);
        } catch (SQLException exception) {
            System.err.println(
                    "Не удалось создать администратора: проверьте доступ к БД и применение миграций"
            );
            System.exit(1);
        }
    }

    private static long createAdmin(
            Connection connection,
            String username,
            String passwordHash
    ) throws SQLException {
        String sql = """
                INSERT INTO users (username, password_hash, role)
                VALUES (?, ?, 'ADMIN')
                ON CONFLICT (username) DO NOTHING
                RETURNING id
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalArgumentException(
                            "Не удалось создать администратора: логин уже занят"
                    );
                }
                return result.getLong("id");
            }
        }
    }

    private static void validateCredentials(
            String username,
            String password
    ) {
        if (username.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Задайте ADMIN_USERNAME и ADMIN_PASSWORD");
        }
        if (username.length() > 50) {
            throw new IllegalArgumentException(
                    "ADMIN_USERNAME должен содержать не больше 50 символов"
            );
        }
        if (password.length() < 8 || password.length() > 32) {
            throw new IllegalArgumentException(
                    "ADMIN_PASSWORD должен содержать от 8 до 32 символов"
            );
        }
        if (!password.matches("[\\x20-\\x7EА-Яа-яЁё]*")) {
            throw new IllegalArgumentException("ADMIN_PASSWORD содержит недопустимые символы");
        }
    }

    private static String environment(
            String name,
            String defaultValue
    ) {
        String value = System.getenv(name);
        return value == null || value.isEmpty() ? defaultValue : value;
    }
}
