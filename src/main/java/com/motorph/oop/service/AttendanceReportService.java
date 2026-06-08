package com.motorph.oop.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import com.motorph.oop.dao.AttendanceDaoInterface;
import com.motorph.oop.dao.H2AttendanceDao;
import com.motorph.oop.model.Attendance;
import com.motorph.oop.model.AttendanceReportRow;

public class AttendanceReportService {

    private final AttendanceService attendanceService;
    private final AttendanceDaoInterface attendanceDao;

    public AttendanceReportService() {
        this.attendanceService = new AttendanceService();
        this.attendanceDao = new H2AttendanceDao();
    }


    public List<AttendanceReportRow> buildReportRows(
            String employeeNumber,
            String role,
            LocalDate startDate,
            LocalDate endDate) {

        List<Attendance> attendanceList;
        
        if (isAdminOrHR(role)) {
            attendanceList = attendanceDao.getAllAttendance();
        } else {
            attendanceList = attendanceDao.getAttendanceByEmployee(employeeNumber);
        }

        List<Attendance> filteredList = attendanceList.stream()
                .filter(a -> applyDateFilter(a, startDate, endDate))
                .collect(Collectors.toList());

        return filteredList.stream()
                .map(this::convertToReportRow)
                .collect(Collectors.toList());
    }

    public List<AttendanceReportRow> buildReportRowsByPeriod(
            String employeeNumber,
            String role,
            String period) {

        LocalDate startDate = null;
        LocalDate endDate = null;

        if (period != null && !period.isEmpty()) {
            if (period.matches("\\d{4}")) {
                int year = Integer.parseInt(period);
                startDate = LocalDate.of(year, 1, 1);
                endDate = LocalDate.of(year, 12, 31);
            } else if (period.matches("\\d{4}-\\d{2}")) {
                String[] parts = period.split("-");
                int year = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);
                startDate = LocalDate.of(year, month, 1);
                endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
            }
        }

        return buildReportRows(employeeNumber, role, startDate, endDate);
    }

    public List<AttendanceReportRow> buildReportRowsForMonth(
            String employeeNumber,
            String role,
            int year,
            int month) {

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        return buildReportRows(employeeNumber, role, startDate, endDate);
    }

    public List<AttendanceReportRow> buildReportRowsForYear(
            String employeeNumber,
            String role,
            int year) {

        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);

        return buildReportRows(employeeNumber, role, startDate, endDate);
    }


    private boolean isAdminOrHR(String role) {
        return role != null && ("HR".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role));
    }

    private boolean applyDateFilter(Attendance attendance, LocalDate startDate, LocalDate endDate) {
        LocalDate attDate = attendance.getDate();
        if (startDate != null && attDate.isBefore(startDate)) return false;
        if (endDate != null && attDate.isAfter(endDate)) return false;
        return true;
    }

    private AttendanceReportRow convertToReportRow(Attendance att) {
        return new AttendanceReportRow(
                att.getEmployeeNumber(),
                att.getDate(),
                att.getLogIn(),
                att.getLogOut(),
                att.getTotalHours(),
                attendanceService.getAttendanceStatus(att)
        );
    }
}