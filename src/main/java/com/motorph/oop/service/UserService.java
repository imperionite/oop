package com.motorph.oop.service;

import com.motorph.oop.dao.H2UserDao;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserService {
    private final H2UserDao userDao;

    // public UserService() {
    // this.userDao = new H2UserDao();
    // }

    // Refactor for Dependency Injection; Add a second constructor:
    public UserService() {
        this(new H2UserDao());
    }

    public UserService(H2UserDao userDao) {
        this.userDao = userDao;
    }

    public void createUserForEmployee(String employeeNumber) {
        String username = "user-" + employeeNumber;
        String rawPassword = "password123";
        String passwordHash = hashPassword(rawPassword);
        userDao.createUser(username, passwordHash, "Employee");
    }

    public void deleteUserByEmployeeNumber(String employeeNumber) {

        String username = "user-" + employeeNumber;

        userDao.deleteUser(username);
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    public boolean userExistsByEmployeeNumber(String employeeNumber) {

        String username = "user-" + employeeNumber;
        return userDao.userExists(username);
    }
}
