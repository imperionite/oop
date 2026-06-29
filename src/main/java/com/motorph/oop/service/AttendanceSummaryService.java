package com.motorph.oop.service;

import com.motorph.oop.dao.AttendanceDaoInterface;
import com.motorph.oop.dao.H2AttendanceDao;
import com.motorph.oop.model.Attendance;

import java.util.List;
import java.util.stream.Collectors;

public class AttendanceSummaryService {
    private final AttendanceDaoInterface attendanceDao;
    
    public AttendanceSummaryService() {
        this.attendanceDao = new H2AttendanceDao();
    }
    
    public AttendanceSummaryService(AttendanceDaoInterface attendanceDao) {
        this.attendanceDao = attendanceDao;
    }
    
    /** Get total hours for employee in specific YEAR */
    public double getTotalHoursForYear(String employeeId, int year) {
        List<Attendance> records = attendanceDao.getAllAttendance().stream()
                .filter(a -> a.getEmployeeNumber().equals(employeeId))
                .filter(a -> a.getDate().getYear() == year)
                .collect(Collectors.toList());
        return records.stream().mapToDouble(Attendance::getTotalHours).sum();
    }
    
    /** Get total hours for employee in specific MONTH (1-12) */
    public double getTotalHoursForMonth(String employeeId, int month) {
        List<Attendance> records = attendanceDao.getAllAttendance().stream()
                .filter(a -> a.getEmployeeNumber().equals(employeeId))
                .filter(a -> a.getDate().getMonthValue() == month)
                .collect(Collectors.toList());
        return records.stream().mapToDouble(Attendance::getTotalHours).sum();
    }

    /** Get total hours for employee in a specific MONTH and YEAR. */
    public double getTotalHoursForMonth(String employeeId, int month, int year) {
        List<Attendance> records = attendanceDao.getAllAttendance().stream()
                .filter(a -> a.getEmployeeNumber().equals(employeeId))
                .filter(a -> a.getDate().getMonthValue() == month)
                .filter(a -> a.getDate().getYear() == year)
                .collect(Collectors.toList());
        return records.stream().mapToDouble(Attendance::getTotalHours).sum();
    }
}
