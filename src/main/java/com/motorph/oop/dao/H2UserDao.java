package com.motorph.oop.dao;

import com.motorph.oop.infrastructure.H2DatabaseManager;
import com.motorph.oop.model.Employee;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class H2UserDao {

    public String authenticate(String username, String password) {
        String hashedInput = hashPassword(password.trim());
        String sql = "SELECT role FROM users WHERE username = ? AND password_hash = ?";

        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username.trim());
            pstmt.setString(2, hashedInput);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("role");
                }
            }
        } catch (SQLException e) {
            System.err.println("H2UserDao auth error: " + e.getMessage());
        }
        return null;
    }

    // Uses Employee.determineRole() from CSV data
    public void initializeCredentialsFromCSV() {
        try (Connection conn = H2DatabaseManager.getConnection()) {
            // 1. Clear existing users
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("DELETE FROM users");
            }

            String defaultPass = hashPassword("password123");
            String adminPass = hashPassword("admin123");

            // 2. Create ADMIN user
            String userSql = "MERGE INTO users (username, password_hash, role) KEY(username) VALUES(?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(userSql)) {
                pstmt.setString(1, "admin");
                pstmt.setString(2, adminPass);
                pstmt.setString(3, "ADMIN");
                pstmt.executeUpdate();
                System.out.println("✅ Admin created: admin/admin123");
            }

            // 3. Read employees.csv → Create Employee objects → Use
            // Employee.determineRole()
            int userCount = 0;
            try (InputStream is = H2UserDao.class.getClassLoader().getResourceAsStream("employees.csv");
                    BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

                reader.readLine(); // Skip header
                String line;

                while ((line = reader.readLine()) != null) {
                    String[] fields = parseCSVLine(line);
                    if (fields.length >= 12) {
                        // CREATE Employee object from CSV row
                        Employee emp = new Employee();
                        emp.setEmployeeNumber(fields[0].trim());
                        emp.setPosition(fields[11].trim()); // Position column (index 11)

                        // USE Employee's own determineRole() method!
                        String role = emp.determineRole().name();
                        String username = "user-" + emp.getEmployeeNumber();

                        try (PreparedStatement pstmt = conn.prepareStatement(userSql)) {
                            pstmt.setString(1, username);
                            pstmt.setString(2, defaultPass);
                            pstmt.setString(3, role);
                            pstmt.executeUpdate();
                            userCount++;
                        }
                    }
                }
            }

            System.out.println("✅ Users created from employees.csv: " + userCount);
            System.out.println("📋 Logins: admin/admin123, user-10001/password123");

        } catch (Exception e) {
            System.err.println("User init error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void createUser(String username, String passwordHash, String role) {
        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)";
        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, passwordHash);
            pstmt.setString(3, role);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            String message = e.getMessage();
            if (message != null && message.contains("23505")) {
                throw new RuntimeException("Employee ID already exists", e);
            }
            throw new RuntimeException("Failed to create user account", e);
        }
    }

    public void deleteUser(String username) {
        String sql = "DELETE FROM users WHERE username = ?";
        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            int deleted = pstmt.executeUpdate();
            if (deleted > 0) {
                System.out.println("User deleted: " + username);
            }
        } catch (SQLException e) {
            System.err.println("Failed to delete user " + username + ": " + e.getMessage());
        }
    }

    public boolean userExists(String username) {

        String sql = "SELECT 1 FROM users WHERE username = ?";

        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to check user existence: " + username, e);
        }
    }

    // Fixed CSV parser (handles commas in addresses)
    private String[] parseCSVLine(String line) {
        List<String> fields = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder field = new StringBuilder();

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(field.toString().trim());
                field = new StringBuilder();
            } else {
                field.append(c);
            }
        }
        fields.add(field.toString().trim());
        return fields.toArray(new String[0]);
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
