package com.motorph.oop.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.motorph.oop.infrastructure.H2DatabaseManager;
import com.motorph.oop.model.Attendance;

public class CustomAttendanceDaoImpl implements AttendanceDaoInterface {
    
    @Override
    public List<Attendance> getAllAttendance() {
        List<Attendance> attendances = new ArrayList<>();
        String sql = "SELECT employee_number, date, log_in, log_out FROM attendance ORDER BY date DESC";
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                attendances.add(new Attendance(
                    rs.getString("employee_number"),
                    rs.getObject("date", LocalDate.class),
                    rs.getObject("log_in", LocalTime.class),
                    rs.getObject("log_out", LocalTime.class)
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all attendance: " + e.getMessage());
        }
        return attendances;
    }

    @Override
    public List<Attendance> getAttendanceByEmployee(String employeeNumber) {
        List<Attendance> attendances = new ArrayList<>();
        String sql = "SELECT employee_number, date, log_in, log_out FROM attendance " +
                    "WHERE employee_number = ? ORDER BY date DESC";
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, employeeNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attendances.add(new Attendance(
                        rs.getString("employee_number"),
                        rs.getObject("date", LocalDate.class),
                        rs.getObject("log_in", LocalTime.class),
                        rs.getObject("log_out", LocalTime.class)
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting attendance by employee: " + e.getMessage());
        }
        return attendances;
    }

    public Attendance findTodayAttendance(String employeeNumber, LocalDate date) {
        String sql = "SELECT employee_number, date, log_in, log_out FROM attendance " +
                    "WHERE employee_number = ? AND date = ?";
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, employeeNumber);
            pstmt.setDate(2, Date.valueOf(date));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Attendance(
                        rs.getString("employee_number"),
                        rs.getObject("date", LocalDate.class),
                        rs.getObject("log_in", LocalTime.class),
                        rs.getObject("log_out", LocalTime.class)
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding today's attendance: " + e.getMessage());
        }
        return null;
    }

    public List<Attendance> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Attendance> attendances = new ArrayList<>();
        String sql = "SELECT employee_number, date, log_in, log_out FROM attendance " +
                    "WHERE date BETWEEN ? AND ? ORDER BY date DESC";
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attendances.add(new Attendance(
                        rs.getString("employee_number"),
                        rs.getObject("date", LocalDate.class),
                        rs.getObject("log_in", LocalTime.class),
                        rs.getObject("log_out", LocalTime.class)
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting attendance by date range: " + e.getMessage());
        }
        return attendances;
    }

    public void save(Attendance attendance) {
        String sql = "INSERT INTO attendance (employee_number, date, log_in, log_out) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, attendance.getEmployeeNumber());
            pstmt.setDate(2, Date.valueOf(attendance.getDate()));
            pstmt.setTime(3, attendance.getLogIn() != null ? Time.valueOf(attendance.getLogIn()) : null);
            pstmt.setTime(4, attendance.getLogOut() != null ? Time.valueOf(attendance.getLogOut()) : null);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving attendance: " + e.getMessage());
        }
    }

    public void update(Attendance attendance) {
        String sql = "UPDATE attendance SET log_in = ?, log_out = ? WHERE employee_number = ? AND date = ?";
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTime(1, attendance.getLogIn() != null ? Time.valueOf(attendance.getLogIn()) : null);
            pstmt.setTime(2, attendance.getLogOut() != null ? Time.valueOf(attendance.getLogOut()) : null);
            pstmt.setString(3, attendance.getEmployeeNumber());
            pstmt.setDate(4, Date.valueOf(attendance.getDate()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating attendance: " + e.getMessage());
        }
    }
}