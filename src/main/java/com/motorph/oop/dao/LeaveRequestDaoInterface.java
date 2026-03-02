package com.motorph.oop.dao;

import com.motorph.oop.model.LeaveRequest;
import java.util.List;

/**
 * DAO interface for Leave Request operations.
 * Follows the same pattern as AttendanceDaoInterface and EmployeeDaoInterface.
 */
public interface LeaveRequestDaoInterface {
    
    // Create
    void submitLeave(LeaveRequest leave);
    
    // Read - Get all leave requests
    List<LeaveRequest> getAllLeaves();
    
    // Read - Get leaves by employee
    List<LeaveRequest> getLeavesByEmployee(String employeeNumber);
    
    // Read - Get leaves by status (PENDING, APPROVED, REJECTED)
    List<LeaveRequest> getLeavesByStatus(String status);
    
    // Update - Approve or reject
    void updateLeaveStatus(int leaveId, String newStatus, String reviewedBy);
    
    // Delete (optional - for cancellation)
    void deleteLeave(int leaveId);
}
