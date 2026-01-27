package com.motorph.oop.service;

import com.motorph.oop.model.User;

/**
 * Authentication service contract.
 * Handles user login and returns authenticated user details.
 */
public interface IAuthService {

    /**
     * Authenticates a user and returns the associated User object.
     *
     * @param username login identifier
     * @param password raw password
     * @return authenticated User, or null if invalid
     */
    User authenticate(String username, String password);
}
