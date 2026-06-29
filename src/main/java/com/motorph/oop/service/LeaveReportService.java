package com.motorph.oop.service;

import com.motorph.oop.model.LeaveRequest;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class LeaveReportService {

    private final LeaveRequestService leaveRequestService;
    private final ReportExportService exportService;

    public LeaveReportService() {
        this.leaveRequestService = new LeaveRequestService();
        this.exportService = new ReportExportService();
    }

    /**
     * Get leave report data for a specific employee
     * @param employeeNumber Employee ID
     * @return List of all leave requests for that employee
     */
    public List<LeaveRequest> getLeaveReportByEmployee(String employeeNumber) {
        return leaveRequestService.getEmployeeLeaves(employeeNumber);
    }

    /**
     * Get leave report data for all PENDING leaves
     * @return List of pending leave requests
     */
    public List<LeaveRequest> getPendingLeaveReport() {
        return leaveRequestService.getPendingLeaves();
    }

    /**
     * Get leave report data for all REVIEWED leaves (APPROVED or REJECTED)
     * @return List of reviewed leave requests
     */
    public List<LeaveRequest> getReviewedLeaveReport() {
        List<LeaveRequest> allLeaves = leaveRequestService.getAllLeaves();
        
        return allLeaves.stream()
                .filter(leave -> !"PENDING".equalsIgnoreCase(leave.getStatus()))
                .collect(Collectors.toList());
    }

    /**
     * Get leave report data filtered by status
     * @param status Status filter (APPROVED, REJECTED, PENDING)
     * @return List of leave requests with matching status
     */
    public List<LeaveRequest> getLeaveReportByStatus(String status) {
        return leaveRequestService.getLeavesByStatus(status);
    }

    /**
     * Get leave report data for a specific employee with status filter
     * @param employeeNumber Employee ID
     * @param status Status filter (null = all statuses)
     * @return List of filtered leave requests
     */
    public List<LeaveRequest> getLeaveReportByEmployeeAndStatus(
            String employeeNumber, 
            String status) {
        
        List<LeaveRequest> employeeLeaves = leaveRequestService.getEmployeeLeaves(employeeNumber);
        
        if (status == null || status.isEmpty() || "ALL".equalsIgnoreCase(status)) {
            return employeeLeaves;
        }
        
        return employeeLeaves.stream()
                .filter(leave -> leave.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    /**
     * Get leave report data for a specific date range
     * @param startDate Start date (format: yyyy-MM-dd)
     * @param endDate End date (format: yyyy-MM-dd)
     * @return List of leave requests within date range
     */
    public List<LeaveRequest> getLeaveReportByDateRange(
            String startDate, 
            String endDate) {
        
        List<LeaveRequest> allLeaves = leaveRequestService.getAllLeaves();
        
        if (startDate == null || endDate == null) {
            return allLeaves;
        }
        
        java.time.LocalDate start = java.time.LocalDate.parse(startDate);
        java.time.LocalDate end = java.time.LocalDate.parse(endDate);
        
        return allLeaves.stream()
                .filter(leave -> !leave.getStartDate().isBefore(start) 
                        && !leave.getEndDate().isAfter(end))
                .collect(Collectors.toList());
    }

    private List<LeaveRequest> getLeaveReportByDateRange(LocalDate startDate, LocalDate endDate) {
        List<LeaveRequest> allLeaves = leaveRequestService.getAllLeaves();

        return allLeaves.stream()
                .filter(leave -> startDate == null || !leave.getStartDate().isBefore(startDate))
                .filter(leave -> endDate == null || !leave.getEndDate().isAfter(endDate))
                .collect(Collectors.toList());
    }

    public void exportLeaveSummaryPdf(LocalDate startDate, LocalDate endDate, Path outputFile) {
        List<LeaveRequest> data = getLeaveReportByDateRange(startDate, endDate);

        Map<String, Object> params = new HashMap<>();
        params.put("START_DATE", startDate != null ? startDate.toString() : "All");
        params.put("END_DATE", endDate != null ? endDate.toString() : "All");

        exportService.exportPdf("reports/leave_summary.jrxml", data, params, outputFile);
    }

    /**
     * @return int[] where [0]=PENDING, [1]=APPROVED, [2]=REJECTED
     */
    public int[] getLeaveSummaryCounts() {
        List<LeaveRequest> allLeaves = leaveRequestService.getAllLeaves();
        
        int pending = (int) allLeaves.stream()
                .filter(l -> "PENDING".equalsIgnoreCase(l.getStatus()))
                .count();
        
        int approved = (int) allLeaves.stream()
                .filter(l -> "APPROVED".equalsIgnoreCase(l.getStatus()))
                .count();
        
        int rejected = (int) allLeaves.stream()
                .filter(l -> "REJECTED".equalsIgnoreCase(l.getStatus()))
                .count();
        
        return new int[]{pending, approved, rejected};
    }
}
