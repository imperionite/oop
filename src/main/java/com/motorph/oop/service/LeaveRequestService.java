package com.motorph.oop.service;

import com.motorph.oop.dao.H2LeaveRequestDao;
import com.motorph.oop.dao.LeaveRequestDaoInterface;
import com.motorph.oop.model.LeaveRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Leave Request business logic.
 * Handles validation and coordination between UI and DAO.
 */
public class LeaveRequestService {
    
    private final LeaveRequestDaoInterface leaveDao;
    
    public LeaveRequestService() {
        this.leaveDao = new H2LeaveRequestDao();
    }
    
    /**
     * Submit a new leave request with validation.
     * @return true if successful, false if validation fails
     */
    public boolean submitLeaveRequest(LeaveRequest leave) {
        // Validation 1: Check date range is valid
        if (!leave.isValidDateRange()) {
            System.err.println("❌ Invalid date range: start must be before or equal to end");
            return false;
        }
        
        // Validation 2: Check start date is not in the past
        if (leave.getStartDate().isBefore(LocalDate.now())) {
            System.err.println("❌ Cannot request leave for past dates");
            return false;
        }
        
        // Validation 3: Check for overlapping approved leaves
        List<LeaveRequest> existingLeaves = leaveDao.getLeavesByEmployee(leave.getEmployeeNumber());
        boolean hasOverlap = existingLeaves.stream()
                .filter(LeaveRequest::isApproved)
                .anyMatch(existing -> leave.overlapsWith(existing));
        
        if (hasOverlap) {
            System.err.println("❌ Leave request overlaps with existing approved leave");
            return false;
        }
        
        // All validations passed - submit to database
        leaveDao.submitLeave(leave);
        return true;
    }
    
    /**
     * Get all leave requests for a specific employee.
     */
    public List<LeaveRequest> getEmployeeLeaves(String employeeNumber) {
        return leaveDao.getLeavesByEmployee(employeeNumber);
    }
    
    /**
     * Get all pending leave requests (for HR/Admin approval).
     */
    public List<LeaveRequest> getPendingLeaves() {
        return leaveDao.getLeavesByStatus("PENDING");
    }
    
    /**
     * Get leave history (approved/rejected) for an employee.
     */
    public List<LeaveRequest> getLeaveHistory(String employeeNumber) {
        return leaveDao.getLeavesByEmployee(employeeNumber).stream()
                .filter(leave -> !leave.isPending())
                .collect(Collectors.toList());
    }
    
    /**
     * Approve a leave request.
     */
    public void approveLeave(int leaveId, String reviewerUsername) {
        leaveDao.updateLeaveStatus(leaveId, "APPROVED", reviewerUsername);
    }
    
    /**
     * Reject a leave request.
     */
    public void rejectLeave(int leaveId, String reviewerUsername) {
        leaveDao.updateLeaveStatus(leaveId, "REJECTED", reviewerUsername);
    }
    
    /**
     * Get all leave requests (for HR reports).
     */
    public List<LeaveRequest> getAllLeaves() {
        return leaveDao.getAllLeaves();
    }
    
    /**
     * Calculate total approved leave days for an employee.
     */
    public long getTotalApprovedDays(String employeeNumber) {
        return leaveDao.getLeavesByEmployee(employeeNumber).stream()
                .filter(LeaveRequest::isApproved)
                .mapToLong(LeaveRequest::getDaysCount)
                .sum();
    }
}
