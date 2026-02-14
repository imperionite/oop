package com.motorph.oop.service;

import com.motorph.oop.model.User;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Implements authentication by checking username/password CSV.
 * Extends BaseCsvService for CSV handling.
 */
public class AuthServiceImpl extends BaseCsvService implements IAuthService {

    private static final String AUTH_FILE = "credentials.csv";

    private String inputUsername;
    private String inputHashedPassword;
    private User authenticatedUser;

    @Override
    public User authenticate(String username, String password) {
        // Emergency admin account
        if ("admin".equals(username) && "admin123".equals(password)) {
            return new User("admin", "HR", "0000");
        }

        inputUsername = username;
        inputHashedPassword = hashPassword(password);
        authenticatedUser = null;

        try (BufferedReader br = getReader(AUTH_FILE)) {
            String line;
            while ((line = br.readLine()) != null && authenticatedUser == null) {
                handleRecord(parseLine(line));
            }
        } catch (Exception e) {
            System.err.println("Authentication error: " + e.getMessage());
        }

        return authenticatedUser;
    }

    @Override
    protected void handleRecord(String[] data) {
        // Checks CSV record against input credentials
        if (data.length < 3)
            return;

        String csvUsername = data[0].trim();
        String csvHash = data[1].trim();
        String role = data[2].trim();

        if (csvUsername.equalsIgnoreCase(inputUsername)
                && csvHash.equals(inputHashedPassword)) {

            String empId = extractEmployeeId(csvUsername);
            authenticatedUser = new User(csvUsername, role, empId);
        }
    }

    private String extractEmployeeId(String username) {
        if (username.contains("-"))
            return username.split("-", 2)[1];
        return "0";
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            return "";
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes)
            sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
