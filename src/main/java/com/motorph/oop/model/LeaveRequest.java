package com.motorph.oop.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a leave request submitted by an employee.
 * Handles sick leave, vacation leave, and other leave types.
 */
public class LeaveRequest {
    
    private int id;
    private String employeeNumber;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String status; // PENDING, APPROVED, REJECTED
    private LocalDateTime submittedDate;
    private String reviewedBy;
    private LocalDateTime reviewedDate;
    
    // Default constructor
    public LeaveRequest() {
        this.status = "PENDING";
        this.submittedDate = LocalDateTime.now();
    }
    
    // Constructor for new leave request
    public LeaveRequest(String employeeNumber, LocalDate startDate, LocalDate endDate, String reason) {
        this();
        this.employeeNumber = employeeNumber;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
    }
    
    // Validation: start date must be before or equal to end date
    public boolean isValidDateRange() {
        if (startDate == null || endDate == null) {
            return false;
        }
        return !startDate.isAfter(endDate);
    }
    
    // Check if there's overlap with another leave request
    public boolean overlapsWith(LeaveRequest other) {
        if (other == null || !isValidDateRange() || !other.isValidDateRange()) {
            return false;
        }
        return !(this.endDate.isBefore(other.startDate) || this.startDate.isAfter(other.endDate));
    }
    
    // Calculate number of days
    public long getDaysCount() {
        if (!isValidDateRange()) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }
    
    // Status check methods
    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(status);
    }
    
    public boolean isApproved() {
        return "APPROVED".equalsIgnoreCase(status);
    }
    
    public boolean isRejected() {
        return "REJECTED".equalsIgnoreCase(status);
    }
    
    // Approve the leave request
    public void approve(String reviewerUsername) {
        this.status = "APPROVED";
        this.reviewedBy = reviewerUsername;
        this.reviewedDate = LocalDateTime.now();
    }
    
    // Reject the leave request
    public void reject(String reviewerUsername) {
        this.status = "REJECTED";
        this.reviewedBy = reviewerUsername;
        this.reviewedDate = LocalDateTime.now();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getEmployeeNumber() {
        return employeeNumber;
    }
    
    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getSubmittedDate() {
        return submittedDate;
    }
    
    public void setSubmittedDate(LocalDateTime submittedDate) {
        this.submittedDate = submittedDate;
    }
    
    public String getReviewedBy() {
        return reviewedBy;
    }
    
    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }
    
    public LocalDateTime getReviewedDate() {
        return reviewedDate;
    }
    
    public void setReviewedDate(LocalDateTime reviewedDate) {
        this.reviewedDate = reviewedDate;
    }
    
    @Override
    public String toString() {
        return String.format("LeaveRequest[id=%d, emp=%s, %s to %s, status=%s]",
                id, employeeNumber, startDate, endDate, status);
    }
}
