package com.motorph.oop.service;

import com.motorph.oop.model.User;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Authentication service implementation using CSV-based credentials storage.
 * Supports emergency admin access and SHA-256 hashed password verification.
 * 
 * Expected credentials.csv format (src/main/resources/credentials.csv):
 * username,hashedPassword,role
 * user-10001,5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d6,Manager
 */
public class AuthServiceImpl implements IAuthService {

    private static final String AUTH_FILE = "credentials.csv";
    private static final String EMERGENCY_ADMIN = "admin";
    private static final String EMERGENCY_PASSWORD = "admin123";

    /**
     * Authenticates a user against CSV credentials or emergency admin credentials.
     * 
     * Authentication Flow:
     * 1. Check emergency admin credentials (admin/admin123)
     * 2. Hash input password using SHA-256
     * 3. Read credentials.csv and match username/hash/role
     * 
     * CSV username format: user-{employeeId} (extracts employeeId for User
     * constructor)
     * 
     * @param username username to authenticate (case-insensitive match)
     * @param password plain text password to verify
     * @return authenticated User object or null if authentication fails
     */
    @Override
    public User authenticate(String username, String password) {
        // Emergency admin access for lead/tester (never disable in production)
        if (EMERGENCY_ADMIN.equals(username) && EMERGENCY_PASSWORD.equals(password)) {
            return new User(EMERGENCY_ADMIN, "HR", "0000");
        }

        String hashedPassword = hashPassword(password);
        if (hashedPassword.isEmpty()) {
            return null;
        }

        return authenticateFromCsv(username, hashedPassword);
    }

    /**
     * Authenticates user against credentials CSV file.
     * 
     * Expected CSV columns:
     * 0. username (format: user-XXXXX)
     * 1. SHA-256 hashed password (64 hex characters)
     * 2. role (Manager,Supervisor,Employee)
     * 
     * @param username       username to match
     * @param hashedPassword SHA-256 hash of input password
     * @return User object if authenticated, null otherwise
     */
    private User authenticateFromCsv(String username, String hashedPassword) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(AUTH_FILE)) {
            if (is == null) {
                System.err.println("Credentials file not found: " + AUTH_FILE);
                return null;
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] credentials = parseCsvLine(line);
                    if (credentials.length < 3) {
                        continue; // Skip malformed lines
                    }

                    if (matchesCredentials(username, hashedPassword, credentials)) {
                        return createUserFromCredentials(credentials);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading credentials file: " + e.getMessage());
        }
        return null;
    }

    /**
     * Parses CSV line into username, hash, role array.
     * Handles basic comma separation (assumes no commas in fields).
     */
    private String[] parseCsvLine(String line) {
        return line.split(",");
    }

    /**
     * Checks if provided credentials match CSV record.
     */
    private boolean matchesCredentials(String username, String hashedPassword, String[] credentials) {
        String csvUsername = credentials[0].trim();
        String csvHash = credentials[1].trim();

        return csvUsername.equalsIgnoreCase(username) && csvHash.equals(hashedPassword);
    }

    /**
     * Creates User object from authenticated CSV credentials.
     * Extracts employee ID from username format "user-10001" -> "10001"
     */
    private User createUserFromCredentials(String[] credentials) {
        String username = credentials[0].trim();
        String role = credentials[2].trim(); // Changed from index 1 to 2
        String empId = extractEmployeeId(username);
        return new User(username, role, empId);
    }

    /**
     * Extracts employee ID from username format "user-XXXXX".
     * Returns "0" if format doesn't match.
     */
    private String extractEmployeeId(String username) {
        if (username.contains("-")) {
            String[] parts = username.split("-", 2);
            return parts.length > 1 ? parts[1].trim() : "0";
        }
        return "0";
    }

    /**
     * Generates SHA-256 hash of password using UTF-8 encoding.
     * Matches hashing algorithm used to create credentials.csv hashes.
     * 
     * @param password plain text password
     * @return 64-character hexadecimal SHA-256 hash, or empty string on error
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (Exception e) {
            System.err.println("Password hashing failed: " + e.getMessage());
            return "";
        }
    }

    /**
     * Converts byte array to lowercase hexadecimal string.
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
