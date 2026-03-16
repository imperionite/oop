package com.motorph.oop.service;

import com.motorph.oop.dao.AttendanceDaoInterface;
import com.motorph.oop.dao.H2AttendanceDao;
import com.motorph.oop.model.Attendance;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendanceService {

    private final AttendanceDaoInterface attendanceDao;

    public AttendanceService() {
        this.attendanceDao = new H2AttendanceDao();
    }

    public List<Attendance> getAttendanceHistory(String employeeId, String role) {

        if ("HR".equalsIgnoreCase(role) || "Admin".equalsIgnoreCase(role)) {
            return attendanceDao.getAllAttendance();
        }

        return attendanceDao.getAttendanceByEmployee(employeeId);
    }

    public String recordAttendance(String employeeId,
            LocalDate date,
            LocalTime timeIn,
            LocalTime timeOut) {

        if (timeOut.isBefore(timeIn)) {
            return "Time out cannot be before time in.";
        }

        Attendance attendance = new Attendance(
                employeeId,
                date,
                timeIn,
                timeOut);

        attendanceDao.saveAttendance(attendance);

        return "Attendance successfully recorded.";
    }

    public double calculateTotalHours(List<Attendance> records) {

        return records.stream()
                .mapToDouble(Attendance::getTotalHours)
                .sum();
    }

    public double calculateWorkHours(LocalTime in, LocalTime out) {

        Duration duration = Duration.between(in, out);

        return duration.toMinutes() / 60.0;
    }

    public String getAttendanceStatus(Attendance attendance) {

        double hours = attendance.getTotalHours();

        if (hours > 8) {
            return "Overtime";
        }

        if (hours < 8) {
            return "Undertime";
        }

        return "Complete";
    }

    public void deleteAttendanceByEmployee(String employeeNumber) {

        attendanceDao.deleteAttendanceByEmployee(employeeNumber);
    }
}