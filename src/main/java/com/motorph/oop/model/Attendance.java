package com.motorph.oop.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class Attendance {
    private String employeeNumber;
    private LocalDate date;
    private LocalTime logIn;
    private LocalTime logOut;
    
    // Constructor for existing records (from database)
    public Attendance(String employeeNumber, LocalDate date, LocalTime logIn, LocalTime logOut) {
        this.employeeNumber = employeeNumber;
        this.date = date;
        this.logIn = logIn;
        this.logOut = logOut;
    }
    
    // Constructor for time-in 
    public Attendance(String employeeNumber, LocalTime logIn) {
        this.employeeNumber = employeeNumber;
        this.logIn = logIn;
        this.date = LocalDate.now();  // System date 
        this.logOut = null;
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
    
    // Setters
    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public void setLogIn(LocalTime logIn) {
        this.logIn = logIn;
    }
    
    public void setLogOut(LocalTime logOut) {
        this.logOut = logOut;
    }
    
    // Helper Methods
    public boolean isComplete() {
        return logIn != null && logOut != null;
    }
    
    public double getTotalHours() {
        if (logIn == null || logOut == null) {
            return 0.0;
        }
        
        Duration duration = Duration.between(logIn, logOut);
        double hours = duration.toMinutes() / 60.0;
        
        
        return Math.round(hours * 100.0) / 100.0;
    }
    
    @Override
    public String toString() {
        return String.format("Attendance[emp=%s, date=%s, in=%s, out=%s, hours=%.2f]",
                employeeNumber, date, logIn, logOut, getTotalHours());
    }
}