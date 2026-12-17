package com.campusx.auth;

import com.campusx.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthService {

    public static boolean register(
            String fullName,
            String email,
            String password
    ) {
        String sql = """
                INSERT INTO users
                (full_name, email, password_hash, password_salt, role)
                VALUES (?, ?, ?, ?, 'STUDENT')
                """;

        try {
            String salt = PasswordUtil.generateSalt();
            String hash = PasswordUtil.hashPassword(password, salt);

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, fullName.trim());
                statement.setString(2, email.trim().toLowerCase());
                statement.setString(3, hash);
                statement.setString(4, salt);

                return statement.executeUpdate() == 1;
            }

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static UserSession.User login(String email, String password) {

        String sql = """
                SELECT id, full_name, email, password_hash, password_salt, role
                FROM users
                WHERE email = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email.trim().toLowerCase());

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    String storedHash = result.getString("password_hash");
                    String salt = result.getString("password_salt");

                    if (PasswordUtil.verifyPassword(
                            password, salt, storedHash)) {

                        return new UserSession.User(
                                result.getInt("id"),
                                result.getString("full_name"),
                                result.getString("email"),
                                result.getString("role")
                        );
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}