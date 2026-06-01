package com.motorph.oop.tests;

import com.motorph.oop.service.LeaveReportService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class LeaveReportServiceTest {

    @Test
    void leaveReportServiceCanBeCreated() {
        assertNotNull(new LeaveReportService());
    }

    @Disabled("TODO: Enable after JasperReportRunner and leave test data are implemented.")
    @Test
    void exportsLeaveSummaryPdf() {
        LeaveReportService service = new LeaveReportService();
        service.exportEmployeeLeavePdf("10001", Path.of("target/report-tests/leave-summary.pdf"));
    }
}
