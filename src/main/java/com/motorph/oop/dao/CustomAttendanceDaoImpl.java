package com.motorph.oop.dao;

import com.motorph.oop.infrastructure.H2DatabaseManager;
import com.motorph.oop.model.Attendance;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CustomAttendanceDaoImpl implements AttendanceDaoInterface {

    @Override
    public List<Attendance> getAllAttendance() {
        List<Attendance> attendances = new ArrayList<>();
        String sql = "SELECT * FROM attendance ORDER BY date DESC";
        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                attendances.add(mapResultSetToAttendance(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error getting all attendance", e);
        }
        return attendances;
    }

    @Override
    public List<Attendance> getAttendanceByEmployee(String employeeNumber) {
        List<Attendance> attendances = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE employee_number = ? ORDER BY date DESC";
        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, employeeNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attendances.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error getting attendance by employee", e);
        }
        return attendances;
    }

    @Override
    public Attendance findTodayAttendance(String employeeNumber, LocalDate date) {
        String sql = "SELECT * FROM attendance WHERE employee_number = ? AND date = ?";
        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, employeeNumber);
            pstmt.setDate(2, Date.valueOf(date));
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAttendance(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding today's attendance", e);
        }
        return null;
    }

    @Override
    public List<Attendance> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Attendance> attendances = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE date BETWEEN ? AND ? ORDER BY date DESC";
        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attendances.add(mapResultSetToAttendance(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error getting attendance by date range", e);
        }
        return attendances;
    }

    @Override
    public void saveAttendance(Attendance attendance) {
        String sql = "INSERT INTO attendance (employee_number, date, log_in, log_out) VALUES (?, ?, ?, ?)";
        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, attendance.getEmployeeNumber());
            pstmt.setDate(2, Date.valueOf(attendance.getDate()));
            pstmt.setTime(3, attendance.getLogIn() != null ? Time.valueOf(attendance.getLogIn()) : null);
            pstmt.setTime(4, attendance.getLogOut() != null ? Time.valueOf(attendance.getLogOut()) : null);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving attendance", e);
        }
    }

    @Override
    public void updateAttendance(Attendance attendance) {
        String sql = "UPDATE attendance SET log_in = ?, log_out = ? WHERE employee_number = ? AND date = ?";
        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setTime(1, attendance.getLogIn() != null ? Time.valueOf(attendance.getLogIn()) : null);
            pstmt.setTime(2, attendance.getLogOut() != null ? Time.valueOf(attendance.getLogOut()) : null);
            pstmt.setString(3, attendance.getEmployeeNumber());
            pstmt.setDate(4, Date.valueOf(attendance.getDate()));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating attendance", e);
        }
    }

    @Override
    public void deleteAttendanceByEmployee(String employeeNumber) {

        String sql = "DELETE FROM attendance WHERE employee_number = ?";

        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, employeeNumber);

            int rows = pstmt.executeUpdate();

            System.out.println("Deleted attendance records: " + rows);

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting attendance for employee: " + employeeNumber, e);
        }
    }

    private Attendance mapResultSetToAttendance(ResultSet rs) throws SQLException {
        Attendance a = new Attendance(
                rs.getString("employee_number"),
                rs.getObject("date", LocalDate.class),
                rs.getObject("log_in", LocalTime.class),
                rs.getObject("log_out", LocalTime.class));
        return a;
    }

}