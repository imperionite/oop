package com.motorph.oop.service;

import java.time.Duration;  
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.motorph.oop.dao.CustomAttendanceDaoImpl;
import com.motorph.oop.model.Attendance;

public class AttendanceService {
    
    private CustomAttendanceDaoImpl attendanceDao;
    
    // Constructor with default DAO
    public AttendanceService() {
        this.attendanceDao = new CustomAttendanceDaoImpl();  // Now all methods are available
    }
    
    public AttendanceService(CustomAttendanceDaoImpl attendanceDao) {
        this.attendanceDao = attendanceDao;
    }
    
    public String timeIn(String employeeNumber) {
        // Validate input
        if (employeeNumber == null || employeeNumber.trim().isEmpty()) {
            return "ERROR: Employee number is required";
        }
        
        LocalDate today = LocalDate.now();
        
        Attendance todayRecord = attendanceDao.findTodayAttendance(employeeNumber, today);
        
        if (todayRecord != null) {
            if (todayRecord.getLogOut() == null) {
                return "ERROR: You are already logged in today. Please log out first.";
            } else {
                return "ERROR: You have already completed your attendance for today.";
            }
        }
        
        // Create new attendance record with current time
        LocalTime currentTime = LocalTime.now();
        Attendance newAttendance = new Attendance(employeeNumber, currentTime);
        
        
        attendanceDao.save(newAttendance);
        
        return String.format("SUCCESS: Time-in recorded at %s for employee %s", 
                currentTime, employeeNumber);
    }
    
    public String timeOut(String employeeNumber) {
        // Validate input
        if (employeeNumber == null || employeeNumber.trim().isEmpty()) {
            return "ERROR: Employee number is required";
        }
        
        LocalDate today = LocalDate.now();
        
        
        Attendance todayRecord = attendanceDao.findTodayAttendance(employeeNumber, today);
        
        if (todayRecord == null) {
            return "ERROR: No time-in record found for today. Please log in first.";
        }
        
        if (todayRecord.getLogOut() != null) {
            return "ERROR: You have already logged out today.";
        }
        
        // Set logout time to current time
        LocalTime currentTime = LocalTime.now();
        todayRecord.setLogOut(currentTime);
        
        
        attendanceDao.update(todayRecord);
        
        // Calculate hours worked
        double hoursWorked = todayRecord.getTotalHours();
        
        return String.format("SUCCESS: Time-out recorded at %s. Hours worked: %.2f", 
                currentTime, hoursWorked);
    }
    
    public String getTodayStatus(String employeeNumber) {
        if (employeeNumber == null) {
            return "Unknown";
        }
        
        LocalDate today = LocalDate.now();
        Attendance todayRecord = attendanceDao.findTodayAttendance(employeeNumber, today);
        
        if (todayRecord == null) {
            return "Not Timed In";
        } else if (todayRecord.getLogOut() == null) {
            return "Timed In at " + todayRecord.getLogIn();
        } else {
            return "Completed";
        }
    }
    
    public List<Attendance> getAttendanceHistory(String employeeNumber, String userRole) {
        if (userRole == null) {
            return List.of();
        }
        
        String role = userRole.toUpperCase();
        
        if (role.equals("HR") || role.equals("PAYROLL") || role.equals("ADMIN")) {
            
            return attendanceDao.getAllAttendance();
        } else {
            if (employeeNumber == null || employeeNumber.trim().isEmpty()) {
                return List.of();
            }
            
            return attendanceDao.getAttendanceByEmployee(employeeNumber);
        }
    }
    
    public double calculateTotalHours(List<Attendance> records) {
        if (records == null || records.isEmpty()) {
            return 0.0;
        }
        
        double totalBillableHours = 0.0;
        
        for (Attendance record : records) {
            if (record.getLogIn() != null && record.getLogOut() != null) {
                Duration duration = Duration.between(record.getLogIn(), record.getLogOut());
                double rawHours = duration.toMinutes() / 60.0;
                
                if (rawHours < 0) continue;
                
                double netHours = (rawHours > 5.0) ? (rawHours - 1.0) : rawHours;
                double dailyRegular = Math.min(netHours, 8.0);
                double dailyOvertime = Math.max(0.0, netHours - 8.0);
                
                totalBillableHours += dailyRegular + (dailyOvertime * 1.25);
            }
        }
        
        return Math.round(totalBillableHours * 100.0) / 100.0;
    }
    

    public List<Attendance> getAttendanceForPayroll(String employeeNumber, LocalDate startDate, LocalDate endDate) {
        return attendanceDao.getAttendanceByDateRange(startDate, endDate);  // Fixed this
    }
}