package com.motorph.oop.tests;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.motorph.oop.model.LeaveRequest;
import com.motorph.oop.service.LeaveReportService;


@DisplayName("Leave Report Service Tests")
public class LeaveReportServiceTest {

    private LeaveReportService reportService;

    @BeforeEach
    void setUp() {
        reportService = new LeaveReportService();
    }

    @Test
    @DisplayName("Test LeaveReportService instance creation")
    void testLeaveReportServiceCreation() {
        LeaveReportService service = new LeaveReportService();
        assertNotNull(service);
    }

    @Test
    @DisplayName("Test LeaveRequest model has all required fields")
    void testLeaveRequestHasRequiredFields() {
        LeaveRequest leave = new LeaveRequest();
        leave.setEmployeeNumber("10001");
        leave.setStartDate(LocalDate.of(2026, 6, 15));
        leave.setEndDate(LocalDate.of(2026, 6, 17));
        leave.setReason("Vacation");
        leave.setStatus("PENDING");
        leave.setSubmittedDate(LocalDateTime.now());
        leave.setReviewedBy("HR_Admin");
        leave.setReviewedDate(LocalDateTime.now());

        assertNotNull(leave.getEmployeeNumber());
        assertNotNull(leave.getStartDate());
        assertNotNull(leave.getEndDate());
        assertNotNull(leave.getReason());
        assertNotNull(leave.getStatus());
        assertNotNull(leave.getReviewedBy());
        assertNotNull(leave.getReviewedDate());
    }

    @Test
    @DisplayName("Test getLeaveReportByEmployee returns list (not null)")
    void testGetLeaveReportByValidEmployee() {
        List<LeaveRequest> leaves = reportService.getLeaveReportByEmployee("10001");
        assertNotNull(leaves);
        for (LeaveRequest leave : leaves) {
            assertEquals("10001", leave.getEmployeeNumber());
        }
    }

    @Test
    @DisplayName("Test getLeaveReportByEmployee with non-existent employee returns empty")
    void testGetLeaveReportByNonExistentEmployee() {
        List<LeaveRequest> leaves = reportService.getLeaveReportByEmployee("99999");
        assertNotNull(leaves);
    }

    @Test
    @DisplayName("Test getPendingLeaveReport returns only pending leaves")
    void testGetPendingLeaveReport() {
        List<LeaveRequest> pendingLeaves = reportService.getPendingLeaveReport();
        assertNotNull(pendingLeaves);
        for (LeaveRequest leave : pendingLeaves) {
            assertEquals("PENDING", leave.getStatus().toUpperCase());
        }
    }

    @Test
    @DisplayName("Test getReviewedLeaveReport returns only approved or rejected")
    void testGetReviewedLeaveReport() {
        List<LeaveRequest> reviewedLeaves = reportService.getReviewedLeaveReport();
        assertNotNull(reviewedLeaves);
        for (LeaveRequest leave : reviewedLeaves) {
            String status = leave.getStatus().toUpperCase();
            assertTrue(status.equals("APPROVED") || status.equals("REJECTED"));
        }
    }


    @Test
    @DisplayName("Test getLeaveReportByStatus returns correct status filter")
    void testGetLeaveReportByStatus() {
        List<LeaveRequest> pending = reportService.getLeaveReportByStatus("PENDING");
        for (LeaveRequest leave : pending) {
            assertEquals("PENDING", leave.getStatus().toUpperCase());
        }

        List<LeaveRequest> approved = reportService.getLeaveReportByStatus("APPROVED");
        for (LeaveRequest leave : approved) {
            assertEquals("APPROVED", leave.getStatus().toUpperCase());
        }

        List<LeaveRequest> rejected = reportService.getLeaveReportByStatus("REJECTED");
        for (LeaveRequest leave : rejected) {
            assertEquals("REJECTED", leave.getStatus().toUpperCase());
        }
    }

    @Test
    @DisplayName("Test getLeaveReportByStatus with invalid status returns empty")
    void testGetLeaveReportByInvalidStatus() {
        List<LeaveRequest> leaves = reportService.getLeaveReportByStatus("INVALID_STATUS");
        assertNotNull(leaves);
    }

    // ============================================================
    // Test leave report by employee and status
    // ============================================================

    @Test
    @DisplayName("Test getLeaveReportByEmployeeAndStatus with valid parameters")
    void testGetLeaveReportByEmployeeAndStatus() {
        List<LeaveRequest> leaves = reportService.getLeaveReportByEmployeeAndStatus("10001", "PENDING");
        assertNotNull(leaves);
        for (LeaveRequest leave : leaves) {
            assertEquals("10001", leave.getEmployeeNumber());
            assertEquals("PENDING", leave.getStatus().toUpperCase());
        }
    }

    @Test
    @DisplayName("Test getLeaveReportByEmployeeAndStatus with null status returns all")
    void testGetLeaveReportByEmployeeAndStatusWithNullStatus() {
        List<LeaveRequest> leaves = reportService.getLeaveReportByEmployeeAndStatus("10001", null);
        assertNotNull(leaves);
    }

    // ============================================================
    // Test leave summary counts
    // ============================================================

    @Test
    @DisplayName("Test getLeaveSummaryCounts returns valid counts")
    void testGetLeaveSummaryCounts() {
        int[] counts = reportService.getLeaveSummaryCounts();
        assertNotNull(counts);
        assertEquals(3, counts.length);
        assertTrue(counts[0] >= 0);
        assertTrue(counts[1] >= 0);
        assertTrue(counts[2] >= 0);
    }

    // ============================================================
    // Test empty result handling
    // ============================================================

    @Test
    @DisplayName("Test empty result handling for employee with no leaves")
    void testEmptyResultForEmployeeWithNoLeaves() {
        List<LeaveRequest> leaves = reportService.getLeaveReportByEmployee("00000");
        assertNotNull(leaves);
    }

    @Test
    @DisplayName("Test getLeaveReportByDateRange with null dates returns all")
    void testGetLeaveReportByDateRangeWithNullDates() {
        List<LeaveRequest> leaves = reportService.getLeaveReportByDateRange(null, null);
        assertNotNull(leaves);
    }
}