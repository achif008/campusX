
package com.campusx.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/campusx";

    public static Connection getConnection() throws SQLException {

        String user = System.getenv().getOrDefault(
                "CAMPUSX_DB_USER", "root");

        String password = System.getenv("CAMPUSX_DB_PASSWORD");

        if (password == null) {
            throw new SQLException(
                    "MySQL password not configured.");
        }

        return DriverManager.getConnection(URL, user, password);
    }
}
