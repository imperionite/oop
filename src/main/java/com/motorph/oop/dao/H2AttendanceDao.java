package com.motorph.oop.dao;

import com.motorph.oop.infrastructure.H2DatabaseManager;
import com.motorph.oop.model.Attendance;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class H2AttendanceDao implements AttendanceDaoInterface {
    
    @Override
    public List<Attendance> getAllAttendance() {
        List<Attendance> attendances = new ArrayList<>();
        String sql = "SELECT employee_number, date, log_in, log_out FROM attendance ORDER BY date DESC";
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                attendances.add(mapResultSetToAttendance(rs));
            }
        } catch (SQLException e) {
            System.err.println("H2AttendanceDao.getAllAttendance error: " + e.getMessage());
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
                    attendances.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("H2AttendanceDao.getAttendanceByEmployee error: " + e.getMessage());
        }
        return attendances;
    }
    
    private Attendance mapResultSetToAttendance(ResultSet rs) throws SQLException {
        return new Attendance(
            rs.getString("employee_number"),
            rs.getObject("date", LocalDate.class),
            rs.getObject("log_in", LocalTime.class),
            rs.getObject("log_out", LocalTime.class)
        );
    }
}
