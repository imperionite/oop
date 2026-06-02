package com.motorph.oop.tests;

import com.motorph.oop.service.AttendanceReportService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class AttendanceReportServiceTest {

    @Test
    void attendanceReportServiceCanBeCreated() {
        assertNotNull(new AttendanceReportService());
    }

    @Disabled("TODO: Enable after JasperReportRunner and attendance test data are implemented.")
    @Test
    void exportsAttendanceSummaryPdf() {
        AttendanceReportService service = new AttendanceReportService();
        service.exportPdf("10001", "EMPLOYEE", Path.of("target/report-tests/attendance-summary.pdf"));
    }
}
