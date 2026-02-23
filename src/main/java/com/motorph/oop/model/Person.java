package com.motorph.oop.model;

import java.time.LocalDate;
import java.time.Period;

public abstract class Person {

    protected String firstName;
    protected String lastName;
    protected LocalDate birthday;
    protected String address;
    protected String phoneNumber;

    public Person() {
    }

    public Person(String firstName, String lastName, LocalDate birthday,
            String address, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthday = birthday;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    // Common behavior
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Optional but very useful business logic
    public int getAge() {
        if (birthday == null)
            return 0;
        return Period.between(birthday, LocalDate.now()).getYears();
    }

    // Abstract method (must be implemented by subclass)
    public abstract String getRole();

    // Getters and Setters
    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}