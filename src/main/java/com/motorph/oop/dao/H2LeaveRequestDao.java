package com.motorph.oop.dao;

import com.motorph.oop.infrastructure.H2DatabaseManager;
import com.motorph.oop.model.LeaveRequest;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * H2 Database implementation of Leave Request DAO.
 * Handles CRUD operations for leave_requests table.
 */
public class H2LeaveRequestDao implements LeaveRequestDaoInterface {
    
    @Override
    public void submitLeave(LeaveRequest leave) {
        String sql = """
                INSERT INTO leave_requests 
                (employee_number, start_date, end_date, reason, status, submitted_date)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, leave.getEmployeeNumber());
            pstmt.setDate(2, Date.valueOf(leave.getStartDate()));
            pstmt.setDate(3, Date.valueOf(leave.getEndDate()));
            pstmt.setString(4, leave.getReason());
            pstmt.setString(5, leave.getStatus());
            pstmt.setTimestamp(6, Timestamp.valueOf(leave.getSubmittedDate()));
            
            pstmt.executeUpdate();
            System.out.println("DEBUG: executeUpdate() completed successfully");
            System.out.println("✅ Leave request submitted for " + leave.getEmployeeNumber());
            
        } catch (SQLException e) {
            System.err.println("❌ Error submitting leave: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public List<LeaveRequest> getAllLeaves() {
        List<LeaveRequest> leaves = new ArrayList<>();
        String sql = "SELECT * FROM leave_requests ORDER BY submitted_date DESC";
        
        try (Connection conn = H2DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                leaves.add(mapResultSetToLeaveRequest(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting all leaves: " + e.getMessage());
        }
        
        return leaves;
    }
    
    @Override
    public List<LeaveRequest> getLeavesByEmployee(String employeeNumber) {
        List<LeaveRequest> leaves = new ArrayList<>();
        String sql = "SELECT * FROM leave_requests WHERE employee_number = ? ORDER BY submitted_date DESC";
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, employeeNumber);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    leaves.add(mapResultSetToLeaveRequest(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting leaves for " + employeeNumber + ": " + e.getMessage());
        }
        
        return leaves;
    }
    
    @Override
    public List<LeaveRequest> getLeavesByStatus(String status) {
        List<LeaveRequest> leaves = new ArrayList<>();
        String sql = "SELECT * FROM leave_requests WHERE status = ? ORDER BY submitted_date DESC";
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    leaves.add(mapResultSetToLeaveRequest(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting leaves by status: " + e.getMessage());
        }
        
        return leaves;
    }
    
    @Override
    public void updateLeaveStatus(int leaveId, String newStatus, String reviewedBy) {
        String sql = """
                UPDATE leave_requests 
                SET status = ?, reviewed_by = ?, reviewed_date = ?
                WHERE id = ?
                """;
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newStatus);
            pstmt.setString(2, reviewedBy);
            pstmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(4, leaveId);
            
            int updated = pstmt.executeUpdate();
            if (updated > 0) {
                System.out.println("✅ Leave #" + leaveId + " status updated to " + newStatus);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating leave status: " + e.getMessage());
        }
    }
    
    @Override
    public void deleteLeave(int leaveId) {
        String sql = "DELETE FROM leave_requests WHERE id = ?";
        
        try (Connection conn = H2DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, leaveId);
            int deleted = pstmt.executeUpdate();
            
            if (deleted > 0) {
                System.out.println("✅ Leave #" + leaveId + " deleted");
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error deleting leave: " + e.getMessage());
        }
    }
    
    // Helper method to map ResultSet to LeaveRequest object
    private LeaveRequest mapResultSetToLeaveRequest(ResultSet rs) throws SQLException {
        LeaveRequest leave = new LeaveRequest();
        
        leave.setId(rs.getInt("id"));
        leave.setEmployeeNumber(rs.getString("employee_number"));
        leave.setStartDate(rs.getDate("start_date").toLocalDate());
        leave.setEndDate(rs.getDate("end_date").toLocalDate());
        leave.setReason(rs.getString("reason"));
        leave.setStatus(rs.getString("status"));
        leave.setSubmittedDate(rs.getTimestamp("submitted_date").toLocalDateTime());
        
        // These might be null for pending requests
        String reviewedBy = rs.getString("reviewed_by");
        if (reviewedBy != null) {
            leave.setReviewedBy(reviewedBy);
        }
        
        Timestamp reviewedDate = rs.getTimestamp("reviewed_date");
        if (reviewedDate != null) {
            leave.setReviewedDate(reviewedDate.toLocalDateTime());
        }
        
        return leave;
    }
}
