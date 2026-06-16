package com.motorph.oop.tests;

import com.motorph.oop.infrastructure.JasperReportRunner;
import com.motorph.oop.service.ReportExportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;

public class ReportExportServiceTest {

    @Mock
    private JasperReportRunner mockReportRunner;

    private ReportExportService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new ReportExportService(mockReportRunner);
    }

    @Test
    void serviceCanBeCreated() {
        assertNotNull(new ReportExportService());
    }

    @Test
    void throwsExceptionForNullTemplatePath() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf(null, List.of(), Map.of(), Path.of("output.pdf"));
        });
    }

    @Test
    void throwsExceptionForBlankTemplatePath() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf("   ", List.of(), Map.of(), Path.of("output.pdf"));
        });
    }

    @Test
    void throwsExceptionForNullRows() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf("reports/sample.jrxml", null, Map.of(), Path.of("output.pdf"));
        });
    }

    @Test
    void throwsExceptionForNullParameters() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf("reports/sample.jrxml", List.of(), null, Path.of("output.pdf"));
        });
    }

    @Test
    void throwsExceptionForNullOutputPath() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf("reports/sample.jrxml", List.of(), Map.of(), null);
        });
    }

    @Test
    void throwsExceptionForNonPdfExtension() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.exportPdf("reports/sample.jrxml", List.of(), Map.of(), Path.of("output.txt"));
        });
    }

    @Test
    void callsReportRunnerWhenInputsAreValid() {
        String template = "reports/sample.jrxml";
        List<String> rows = List.of("row1", "row2");
        Map<String, Object> params = Map.of("title", "Test Report");
        Path output = Path.of("output.pdf");

        service.exportPdf(template, rows, params, output);

        verify(mockReportRunner).exportPdf(template, rows, params, output);
    }
}
