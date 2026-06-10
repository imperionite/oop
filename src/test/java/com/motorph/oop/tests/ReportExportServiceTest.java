package com.motorph.oop.tests;

import com.motorph.oop.service.ReportExportService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ReportExportServiceTest {

    @Test
    void reportExportServiceCanBeCreated() {
        assertNotNull(new ReportExportService());
    }

    @Test
    void throwsExceptionForNullTemplatePath() {
        ReportExportService service = new ReportExportService();
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf(null, List.of(), Map.of(), Path.of("output.pdf"));
        });
    }

    @Test
    void throwsExceptionForBlankTemplatePath() {
        ReportExportService service = new ReportExportService();
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf("   ", List.of(), Map.of(), Path.of("output.pdf"));
        });
    }

    @Test
    void throwsExceptionForNullRows() {
        ReportExportService service = new ReportExportService();
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf("reports/sample.jrxml", null, Map.of(), Path.of("output.pdf"));
        });
    }

    @Test
    void throwsExceptionForNullParameters() {
        ReportExportService service = new ReportExportService();
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf("reports/sample.jrxml", List.of(), null, Path.of("output.pdf"));
        });
    }

    @Test
    void throwsExceptionForNullOutputPath() {
        ReportExportService service = new ReportExportService();
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf("reports/sample.jrxml", List.of(), Map.of(), null);
        });
    }

    @Test
    void throwsExceptionForNonPdfOutputExtension() {
        ReportExportService service = new ReportExportService();
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf("reports/sample.jrxml", List.of(), Map.of(), Path.of("output.txt"));
        });
    }

    @Disabled("Enable after JasperReportRunner is implemented.")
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
