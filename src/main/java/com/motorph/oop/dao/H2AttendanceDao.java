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
                rs.getObject("log_out", LocalTime.class));
    }

    @Override
    public void saveAttendance(Attendance attendance) {

        String sql = "INSERT INTO attendance (employee_number, date, log_in, log_out) VALUES (?, ?, ?, ?)";

        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, attendance.getEmployeeNumber());
            pstmt.setDate(2, Date.valueOf(attendance.getDate()));
            pstmt.setTime(3, Time.valueOf(attendance.getLogIn()));
            pstmt.setTime(4, Time.valueOf(attendance.getLogOut()));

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

            pstmt.setTime(1, Time.valueOf(attendance.getLogIn()));
            pstmt.setTime(2, Time.valueOf(attendance.getLogOut()));
            pstmt.setString(3, attendance.getEmployeeNumber());
            pstmt.setDate(4, Date.valueOf(attendance.getDate()));

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error updating attendance", e);
        }
    }

    @Override
    public List<Attendance> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {

        List<Attendance> attendanceList = new ArrayList<>();

        String sql = "SELECT * FROM attendance WHERE date BETWEEN ? AND ? ORDER BY date";

        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {

                Attendance attendance = new Attendance(sql, endDate, null, null);

                attendance.setEmployeeNumber(rs.getString("employee_number"));
                attendance.setDate(rs.getDate("date").toLocalDate());

                if (rs.getTime("log_in") != null)
                    attendance.setLogIn(rs.getTime("log_in").toLocalTime());

                if (rs.getTime("log_out") != null)
                    attendance.setLogOut(rs.getTime("log_out").toLocalTime());

                attendanceList.add(attendance);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving attendance by date range", e);
        }

        return attendanceList;
    }

    @Override
    public Attendance findTodayAttendance(String employeeNumber, LocalDate date) {

        String sql = "SELECT * FROM attendance WHERE employee_number = ? AND date = ?";

        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, employeeNumber);
            pstmt.setDate(2, Date.valueOf(date));

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {

                Attendance attendance = new Attendance(sql, date, null, null);

                attendance.setEmployeeNumber(rs.getString("employee_number"));
                attendance.setDate(rs.getDate("date").toLocalDate());

                if (rs.getTime("log_in") != null)
                    attendance.setLogIn(rs.getTime("log_in").toLocalTime());

                if (rs.getTime("log_out") != null)
                    attendance.setLogOut(rs.getTime("log_out").toLocalTime());

                return attendance;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding today's attendance", e);
        }

        return null;
    }

    @Override
    public void deleteAttendanceByEmployee(String employeeNumber) {

        String sql = "DELETE FROM attendance WHERE employee_number = ?";

        try (Connection conn = H2DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, employeeNumber);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete attendance for employee: " + employeeNumber, e);
        }
    }
}
