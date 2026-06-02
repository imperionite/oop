package com.motorph.oop.tests;

import com.motorph.oop.service.ReportExportService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ReportExportServiceTest {

    @Test
    void reportExportServiceCanBeCreated() {
        assertNotNull(new ReportExportService());
    }

    @Disabled("TODO: Enable after JasperReportRunner is implemented.")
    @Test
    void exportsSampleReportPdf() {
        ReportExportService service = new ReportExportService();
        service.exportPdf(
                "reports/sample_report.jrxml",
                List.of(),
                Map.of(),
                Path.of("target/report-tests/sample-report.pdf"));
    }
}
