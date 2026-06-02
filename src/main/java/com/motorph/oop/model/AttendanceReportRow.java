package com.motorph.oop.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Report-friendly attendance row for JasperReports data sources.
 */
public class AttendanceReportRow {

    private final String employeeNumber;
    private final LocalDate date;
    private final LocalTime logIn;
    private final LocalTime logOut;
    private final double totalHours;
    private final String status;

    public AttendanceReportRow(String employeeNumber,
                               LocalDate date,
                               LocalTime logIn,
                               LocalTime logOut,
                               double totalHours,
                               String status) {
        this.employeeNumber = employeeNumber;
        this.date = date;
        this.logIn = logIn;
        this.logOut = logOut;
        this.totalHours = totalHours;
        this.status = status;
    }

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

    public double getTotalHours() {
        return totalHours;
    }

    public String getStatus() {
        return status;
    }
}
