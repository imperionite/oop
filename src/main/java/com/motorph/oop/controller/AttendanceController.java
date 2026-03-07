package com.motorph.oop.controller;

import com.motorph.oop. model.Attendance;
import com.motorph.oop.model.Employee;
import com.motorph.oop.service.AttendanceService;
import com.motorph.oop.service.EmployeeService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendanceController {

    private final AttendanceService attendanceService;
    private final EmployeeService employeeService;

    public AttendanceController() {
        this.attendanceService = new AttendanceService();
        this.employeeService = new EmployeeService();
    }

    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    public Employee getEmployeeById(String id) {
        return employeeService.findEmployeeById(id);
    }

    public String getEmployeeName(String id) {
        Employee e = employeeService.findEmployeeById(id);
        return e != null ? e.getFullName() : "Unknown";
    }

    public List<Attendance> getAttendanceHistory(String employeeId, String role) {
        return attendanceService.getAttendanceHistory(employeeId, role);
    }

    public String recordAttendance(String employeeId,
            LocalDate date,
            LocalTime timeIn,
            LocalTime timeOut) {

        return attendanceService.recordAttendance(employeeId, date, timeIn, timeOut);
    }

    public double calculateTotalHours(List<Attendance> records) {
        return attendanceService.calculateTotalHours(records);
    }

    public String getAttendanceStatus(Attendance attendance) {
        return attendanceService.getAttendanceStatus(attendance);
    }

}