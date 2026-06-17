package com.motorph.oop.tests;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.motorph.oop.model.LeaveRequest;
import com.motorph.oop.service.LeaveRequestService;

@DisplayName("Leave Request Service Tests")
public class LeaveRequestServiceTest {

    @Test
    @DisplayName("Test LeaveRequestService instance creation")
    void testLeaveRequestServiceCreation() {
        LeaveRequestService service = new LeaveRequestService();
        assertNotNull(service);
    }

    @Test
    @DisplayName("Test LeaveRequest model has all required fields")
    void testLeaveRequestHasRequiredFields() {
        LeaveRequest leave = new LeaveRequest();
        leave.setId(1);
        leave.setEmployeeNumber("10001");
        leave.setStartDate(LocalDate.of(2026, 6, 15));
        leave.setEndDate(LocalDate.of(2026, 6, 17));
        leave.setReason("Vacation Leave");
        leave.setStatus("PENDING");
        leave.setSubmittedDate(LocalDateTime.now());
        leave.setReviewedBy("HR_Admin");
        leave.setReviewedDate(LocalDateTime.now());

        assertNotNull(leave.getId());
        assertNotNull(leave.getEmployeeNumber());
        assertNotNull(leave.getStartDate());
        assertNotNull(leave.getEndDate());
        assertNotNull(leave.getReason());
        assertNotNull(leave.getStatus());
        assertNotNull(leave.getSubmittedDate());
        assertNotNull(leave.getReviewedBy());
        assertNotNull(leave.getReviewedDate());
        
        assertEquals("10001", leave.getEmployeeNumber());
        assertEquals("Vacation Leave", leave.getReason());
        assertEquals("PENDING", leave.getStatus());
    }

    @Test
    @DisplayName("Test LeaveRequest toString method")
    void testLeaveRequestToString() {
        LeaveRequest leave = new LeaveRequest();
        leave.setId(5);
        leave.setEmployeeNumber("10001");
        leave.setStartDate(LocalDate.of(2026, 6, 15));
        leave.setEndDate(LocalDate.of(2026, 6, 17));
        leave.setStatus("PENDING");

        String result = leave.toString();
        assertNotNull(result);
        assertTrue(result.contains("10001"));
        assertTrue(result.contains("PENDING"));
    }

    @Test
    @DisplayName("Test LeaveRequest with different statuses")
    void testLeaveRequestDifferentStatuses() {
        // PENDING
        LeaveRequest pending = new LeaveRequest();
        pending.setStatus("PENDING");
        assertEquals("PENDING", pending.getStatus());

        // APPROVED
        LeaveRequest approved = new LeaveRequest();
        approved.setStatus("APPROVED");
        assertEquals("APPROVED", approved.getStatus());

        // REJECTED
        LeaveRequest rejected = new LeaveRequest();
        rejected.setStatus("REJECTED");
        assertEquals("REJECTED", rejected.getStatus());
    }

    @Test
    @DisplayName("Test LeaveRequest date range")
    void testLeaveRequestDateRange() {
        LocalDate start = LocalDate.of(2026, 6, 15);
        LocalDate end = LocalDate.of(2026, 6, 17);
        
        LeaveRequest leave = new LeaveRequest();
        leave.setStartDate(start);
        leave.setEndDate(end);
        
        assertNotNull(leave.getStartDate());
        assertNotNull(leave.getEndDate());
        assertTrue(leave.getStartDate().isBefore(leave.getEndDate()) || 
                   leave.getStartDate().equals(leave.getEndDate()));
    }

    @Test
    @DisplayName("Test LeaveRequest with null dates")
    void testLeaveRequestWithNullDates() {
        LeaveRequest leave = new LeaveRequest();
        leave.setStartDate(null);
        leave.setEndDate(null);
        
        assertNotNull(leave); // Should not throw exception
    }
}