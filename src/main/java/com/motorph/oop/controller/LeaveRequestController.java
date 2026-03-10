package com.motorph.oop.controller;

import com.motorph.oop.model.LeaveRequest;
import com.motorph.oop.service.LeaveRequestService;
import com.motorph.oop.view.LeaveApprovalPanel;
import com.motorph.oop.view.LeaveHistoryPanel;
import com.motorph.oop.view.LeaveRequestFormDialog;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller coordinates View → Service → DAO flow. No business logic.
 */
public class LeaveRequestController {

    private final LeaveRequestService leaveService;

    public LeaveRequestController() {
        this.leaveService = new LeaveRequestService();
    }

    // Submit new leave request
    public boolean submitLeaveRequest(String employeeNumber, LeaveRequest leave) {
        leave.setEmployeeNumber(employeeNumber);
        return leaveService.submitLeaveRequest(leave);
    }

    // Get data for views
    public List<LeaveRequest> getEmployeeLeaves(String employeeNumber) {
        return leaveService.getEmployeeLeaves(employeeNumber);
    }

    public List<LeaveRequest> getPendingLeaves() {
        return leaveService.getPendingLeaves();
    }

    public List<LeaveRequest> getAllLeaves() {
        return leaveService.getAllLeaves();
    }

    public List<LeaveRequest> getLeaveHistory(String employeeNumber) {
        return leaveService.getLeaveHistory(employeeNumber);
    }

    // Approval actions
    public void approveLeave(int leaveId, String reviewerUsername) {
        leaveService.approveLeave(leaveId, reviewerUsername);
    }

    public void rejectLeave(int leaveId, String reviewerUsername) {
        leaveService.rejectLeave(leaveId, reviewerUsername);
    }

    public long calculateDays(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    // View factory methods
    public LeaveRequestFormDialog createLeaveRequestDialog(javax.swing.JFrame parent, String employeeNumber) {
        return new LeaveRequestFormDialog(parent, employeeNumber, this);
    }

    public LeaveHistoryPanel createLeaveHistoryPanel(String employeeNumber) {
        return new LeaveHistoryPanel(employeeNumber, this);
    }

    public LeaveApprovalPanel createLeaveApprovalPanel(String username, String role) {
        return new LeaveApprovalPanel(username, role, this);
    }
}
