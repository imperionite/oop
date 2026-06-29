package com.motorph.oop.controller;

import java.time.LocalDate;
import java.nio.file.Path;
import java.util.List;

import com.motorph.oop.model.LeaveRequest;
import com.motorph.oop.service.LeaveReportService;
import com.motorph.oop.service.LeaveRequestService;
import com.motorph.oop.view.LeaveApprovalPanel;
import com.motorph.oop.view.LeaveHistoryPanel;
import com.motorph.oop.view.LeaveRequestFormDialog;

public class LeaveRequestController {

    private final LeaveRequestService leaveService;
    private final LeaveReportService reportService;  

    public LeaveRequestController() {
        this.leaveService = new LeaveRequestService();
        this.reportService = new LeaveReportService();  
    }
    
    public boolean submitLeaveRequest(String employeeNumber, LeaveRequest leave) {
        leave.setEmployeeNumber(employeeNumber);
        return leaveService.submitLeaveRequest(leave);
    }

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


    /**
     * Get leave report data for a specific employee
     * @param employeeNumber Employee ID
     * @return List of LeaveRequest objects ready for reporting
     */
    public List<LeaveRequest> getLeaveReportByEmployee(String employeeNumber) {
        return reportService.getLeaveReportByEmployee(employeeNumber);
    }

    /**
     * Get leave report data for all PENDING leaves
     * @return List of pending leave requests
     */
    public List<LeaveRequest> getPendingLeaveReport() {
        return reportService.getPendingLeaveReport();
    }

    /**
     * Get leave report data for all REVIEWED leaves (APPROVED or REJECTED)
     * @return List of reviewed leave requests
     */
    public List<LeaveRequest> getReviewedLeaveReport() {
        return reportService.getReviewedLeaveReport();
    }

    /**
     * Get leave report data filtered by status
     * @param status Status (APPROVED, REJECTED, PENDING)
     * @return List of leave requests with matching status
     */
    public List<LeaveRequest> getLeaveReportByStatus(String status) {
        return reportService.getLeaveReportByStatus(status);
    }

    /**
     * Get leave report data for employee with status filter
     * @param employeeNumber Employee ID
     * @param status Status filter (null = all)
     * @return List of filtered leave requests
     */
    public List<LeaveRequest> getLeaveReportByEmployeeAndStatus(
            String employeeNumber, 
            String status) {
        return reportService.getLeaveReportByEmployeeAndStatus(employeeNumber, status);
    }

    /**
     * Get leave summary counts (pending, approved, rejected)
     * @return int array [pending, approved, rejected]
     */
    public int[] getLeaveSummaryCounts() {
        return reportService.getLeaveSummaryCounts();
    }

    public void exportLeaveSummaryReportPdf(LocalDate startDate, LocalDate endDate, Path outputPath) {
        reportService.exportLeaveSummaryPdf(startDate, endDate, outputPath);
    }

    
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
