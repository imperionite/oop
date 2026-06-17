package com.motorph.oop.tests;

import com.motorph.oop.dao.H2UserDao;
import com.motorph.oop.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private H2UserDao userDao;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userDao);
    }


    @Test
    void shouldCreateUserForEmployee() {

        userService.createUserForEmployee("10001");

        verify(userDao).createUser(
                eq("user-10001"),
                anyString(),
                eq("Employee")
        );
    }

    @Test
    void shouldDeleteUserByEmployeeNumber() {

        userService.deleteUserByEmployeeNumber("10001");

        verify(userDao).deleteUser("user-10001");
    }

    @Test
    void shouldReturnTrueWhenUserExists() {

        when(userDao.userExists("user-10001"))
                .thenReturn(true);

        boolean result =
                userService.userExistsByEmployeeNumber("10001");

        assertTrue(result);

        verify(userDao).userExists("user-10001");
    }

    @Test
    void shouldReturnFalseWhenUserDoesNotExist() {

        when(userDao.userExists("user-10001"))
                .thenReturn(false);

        boolean result =
                userService.userExistsByEmployeeNumber("10001");

        assertFalse(result);

        verify(userDao).userExists("user-10001");
    }
}