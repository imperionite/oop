package com.motorph.oop.infrastructure;

import org.h2.tools.Server;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class H2DatabaseManager {

    private static final String DB_URL = "jdbc:h2:mem:payroll;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASS = "";

    private static Server webServer;
    private static int webPort = 8082;

    static {
        startWebConsole();
        initializeSchema();
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private static void initializeSchema() {
        try (Connection connection = getConnection();
             InputStream is = H2DatabaseManager.class
                     .getClassLoader()
                     .getResourceAsStream("db/schema.sql")) {

            if (is == null) {
                throw new RuntimeException("schema.sql not found in resources/db");
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                 Statement stmt = connection.createStatement()) {

                StringBuilder sql = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    sql.append(line).append("\n");
                }

                String[] statements = sql.toString().split(";");

                for (String statement : statements) {
                    if (!statement.trim().isEmpty()) {
                        stmt.execute(statement);
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize schema", e);
        }
    }

    private static void startWebConsole() {
        try {
            for (int port : new int[]{8082, 8083, 8084}) {
                try {
                    webServer = Server.createWebServer("-webPort", String.valueOf(port)).start();
                    webPort = port;
                    System.out.println("H2 Console: http://localhost:" + port);
                    return;
                } catch (Exception ignored) {
                }
            }
        } catch (Exception e) {
            System.err.println("Console error: " + e.getMessage());
        }
    }

    public static void shutdown() {
        if (webServer != null) webServer.stop();
    }

    public static String getWebConsoleUrl() {
        return "http://localhost:" + webPort;
    }
}