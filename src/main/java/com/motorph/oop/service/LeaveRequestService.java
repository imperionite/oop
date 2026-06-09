package com.motorph.oop.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.motorph.oop.dao.H2LeaveRequestDao;
import com.motorph.oop.dao.LeaveRequestDaoInterface;
import com.motorph.oop.model.LeaveRequest;


public class LeaveRequestService {

    private final LeaveRequestDaoInterface leaveDao;

    public LeaveRequestService() {
        this.leaveDao = new H2LeaveRequestDao();
    }

    public boolean submitLeaveRequest(LeaveRequest leave) {
        // Validation 1: Date range valid
        if (!isValidDateRange(leave.getStartDate(), leave.getEndDate())) {
            System.err.println("❌ Invalid date range");
            return false;
        }

        // Validation 2: Future dates only
        if (leave.getStartDate().isBefore(LocalDate.now())) {
            System.err.println("❌ Cannot request past dates");
            return false;
        }

        // Validation 3: No overlap with approved leaves
        if (hasOverlappingApprovedLeave(leave)) {
            System.err.println("❌ Overlaps with approved leave");
            return false;
        }

        leave.setStatus("PENDING");
        leave.setSubmittedDate(LocalDateTime.now());
        leaveDao.submitLeave(leave);
        return true;
    }

    public List<LeaveRequest> getEmployeeLeaves(String employeeNumber) {
        return leaveDao.getLeavesByEmployee(employeeNumber);
    }

    public List<LeaveRequest> getPendingLeaves() {
        return leaveDao.getLeavesByStatus("PENDING");
    }

    public List<LeaveRequest> getLeaveHistory(String employeeNumber) {
        return leaveDao.getLeavesByEmployee(employeeNumber).stream()
                .filter(leave -> !"PENDING".equalsIgnoreCase(leave.getStatus()))
                .collect(Collectors.toList());
    }

    public void approveLeave(int leaveId, String reviewerUsername) {
        leaveDao.updateLeaveStatus(leaveId, "APPROVED", reviewerUsername);
    }

    public void rejectLeave(int leaveId, String reviewerUsername) {
        leaveDao.updateLeaveStatus(leaveId, "REJECTED", reviewerUsername);
    }

    public List<LeaveRequest> getAllLeaves() {
        return leaveDao.getAllLeaves();
    }

public List<LeaveRequest> getLeavesByStatus(String status) {
    return leaveDao.getLeavesByStatus(status);
}
    public long getTotalApprovedDays(String employeeNumber) {
        return leaveDao.getLeavesByEmployee(employeeNumber).stream()
                .filter(leave -> "APPROVED".equalsIgnoreCase(leave.getStatus()))
                .mapToLong(this::calculateDays)
                .sum();
    }

    // Pure business logic methods (Service responsibility)
    private boolean isValidDateRange(LocalDate start, LocalDate end) {
        return start != null && end != null && !start.isAfter(end);
    }

    private boolean hasOverlappingApprovedLeave(LeaveRequest newLeave) {
        List<LeaveRequest> existing = leaveDao.getLeavesByEmployee(newLeave.getEmployeeNumber());
        return existing.stream()
                .filter(leave -> "APPROVED".equalsIgnoreCase(leave.getStatus()))
                .anyMatch(approvedLeave -> overlaps(newLeave, approvedLeave));
    }

    private boolean overlaps(LeaveRequest leave1, LeaveRequest leave2) {
        return !(leave1.getEndDate().isBefore(leave2.getStartDate()) ||
                leave1.getStartDate().isAfter(leave2.getEndDate()));
    }

    private long calculateDays(LeaveRequest leave) {
        if (!isValidDateRange(leave.getStartDate(), leave.getEndDate())) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1;
    }
}
