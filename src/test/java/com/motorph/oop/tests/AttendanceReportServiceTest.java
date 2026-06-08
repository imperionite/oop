package com.motorph.oop.tests;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.motorph.oop.model.AttendanceReportRow;
import com.motorph.oop.service.AttendanceReportService;


@DisplayName("Attendance Report Service Tests")
public class AttendanceReportServiceTest {

    private AttendanceReportService reportService;

    @BeforeEach
    void setUp() {
        reportService = new AttendanceReportService();
    }
    
    @Test
    @DisplayName("Test AttendanceReportRow construction with valid data")
    void testAttendanceReportRowConstruction() {
        AttendanceReportRow row = new AttendanceReportRow(
            "10001",
            LocalDate.of(2026, 6, 8),
            LocalTime.of(8, 0),
            LocalTime.of(17, 0),
            9.0,
            "Overtime"
        );

        assertNotNull(row);
        assertEquals("10001", row.getEmployeeNumber());
        assertEquals(LocalDate.of(2026, 6, 8), row.getDate());
        assertEquals(LocalTime.of(8, 0), row.getLogIn());
        assertEquals(LocalTime.of(17, 0), row.getLogOut());
        assertEquals(9.0, row.getTotalHours());
        assertEquals("Overtime", row.getStatus());
    }

    @Test
    @DisplayName("Test AttendanceReportRow with zero hours")
    void testAttendanceReportRowWithZeroHours() {
        AttendanceReportRow row = new AttendanceReportRow(
            "10002", LocalDate.now(), null, null, 0.0, "Incomplete"
        );

        assertEquals(0.0, row.getTotalHours());
        assertEquals("Incomplete", row.getStatus());
        assertNull(row.getLogIn());
        assertNull(row.getLogOut());
    }

    @Test
    @DisplayName("Test AttendanceReportRow with edge case hours")
    void testAttendanceReportRowWithEdgeCaseHours() {
        // Exactly 8 hours - Complete
        AttendanceReportRow complete = new AttendanceReportRow(
            "10003", LocalDate.now(), LocalTime.of(8, 0), LocalTime.of(16, 0), 8.0, "Complete"
        );
        assertEquals(8.0, complete.getTotalHours());
        assertEquals("Complete", complete.getStatus());

        // Overtime
        AttendanceReportRow overtime = new AttendanceReportRow(
            "10004", LocalDate.now(), LocalTime.of(8, 0), LocalTime.of(18, 0), 10.0, "Overtime"
        );
        assertEquals(10.0, overtime.getTotalHours());
        assertEquals("Overtime", overtime.getStatus());

        // Undertime
        AttendanceReportRow undertime = new AttendanceReportRow(
            "10005", LocalDate.now(), LocalTime.of(10, 0), LocalTime.of(16, 0), 6.0, "Undertime"
        );
        assertEquals(6.0, undertime.getTotalHours());
        assertEquals("Undertime", undertime.getStatus());
    }

    // ============================================================
    // Test attendance report service creation
    // ============================================================

    @Test
    @DisplayName("Test AttendanceReportService instance creation")
    void testAttendanceReportServiceCreation() {
        AttendanceReportService service = new AttendanceReportService();
        assertNotNull(service);
    }

    @Test
    @DisplayName("Test buildReportRows returns list (not null)")
    void testBuildReportRowsReturnsList() {
        List<AttendanceReportRow> rows = reportService.buildReportRows(
            "10001", "EMPLOYEE", null, null
        );
        assertNotNull(rows);
    }

    @Test
@DisplayName("Test buildReportRowsForMonth with valid parameters")
void testBuildReportRowsForMonth() {
    List<AttendanceReportRow> rows = reportService.buildReportRowsForMonth(
        "10001", "EMPLOYEE", 2026, 6
    );
    assertNotNull(rows);
    // Verify all rows are from June 2026 (if any exist)
    for (AttendanceReportRow row : rows) {
        assertEquals(2026, row.getDate().getYear(), "Year should be 2026");
        assertEquals(6, row.getDate().getMonthValue(), "Month should be June");
    }
}

   @Test
@DisplayName("Test buildReportRowsForYear with valid parameters")
void testBuildReportRowsForYear() {
    List<AttendanceReportRow> rows = reportService.buildReportRowsForYear(
        "10001", "EMPLOYEE", 2026
    );

    assertNotNull(rows);
    for (AttendanceReportRow row : rows) {
        assertEquals(2026, row.getDate().getYear(), "Year should be 2026");
    }
}


    @Test
    @DisplayName("Test buildReportRows with non-existent employee handles gracefully")
    void testBuildReportRowsWithNonExistentEmployee() {
        List<AttendanceReportRow> rows = reportService.buildReportRows(
            "99999", "EMPLOYEE", null, null
        );
        assertNotNull(rows);
        
    }

    @Test
    @DisplayName("Test buildReportRows with null parameters handles gracefully")
    void testBuildReportRowsWithNullParameters() {
        List<AttendanceReportRow> rows = reportService.buildReportRows(
            null, "ADMIN", null, null
        );
        assertNotNull(rows);
    }

    @Test
    @DisplayName("Test buildReportRows with future date returns empty list")
    void testBuildReportRowsWithNoMatchingDateRange() {
        List<AttendanceReportRow> rows = reportService.buildReportRows(
            "10001", "EMPLOYEE",
            LocalDate.of(2027, 1, 1),
            LocalDate.of(2027, 12, 31)
        );
        assertNotNull(rows);
        assertTrue(rows.isEmpty());
    }

}