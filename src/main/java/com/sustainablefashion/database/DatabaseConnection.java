package com.sustainablefashion.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        Properties properties = new Properties();

        try (InputStream input = DatabaseConnection.class
                .getResourceAsStream("/db.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Could not find db.properties in src/main/resources"
                );
            }

            properties.load(input);

            URL = properties.getProperty("db.url");
            USERNAME = properties.getProperty("db.username");
            PASSWORD = properties.getProperty("db.password", "");

        } catch (IOException exception) {
            throw new ExceptionInInitializerError(
                    "Could not load database properties: "
                            + exception.getMessage()
            );
        }
    }

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}