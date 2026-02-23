package com.motorph.oop.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Attendance {
    private final String employeeNumber;
    private final LocalDate date;
    private final LocalTime logIn;
    private final LocalTime logOut;

    public Attendance(String employeeNumber, LocalDate date, LocalTime logIn, LocalTime logOut) {
        this.employeeNumber = employeeNumber;
        this.date = date;
        this.logIn = logIn;
        this.logOut = logOut;
    }

    // Getters
    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getLogIn() {
        return logIn;
    }

    public LocalTime getLogOut() {
        return logOut;
    }
}