package com.motorph.oop.service;

import com.motorph.oop.infrastructure.JasperReportRunner;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Map;

/**
 * Shared service entry point for report exports.
 */
public class ReportExportService {

    private final JasperReportRunner reportRunner;

    public ReportExportService() {
        this(new JasperReportRunner());
    }

    public ReportExportService(JasperReportRunner reportRunner) {
        this.reportRunner = reportRunner;
    }

    public void exportPdf(String templateResourcePath,
                          Collection<?> rows,
                          Map<String, Object> parameters,
                          Path outputFile) {

        // Validation
        if (templateResourcePath == null || templateResourcePath.isBlank()) {
            throw new IllegalArgumentException("Template path cannot be null or blank.");
        }
        if (rows == null) {
            throw new IllegalArgumentException("Rows collection cannot be null.");
        }
        if (parameters == null) {
            throw new IllegalArgumentException("Parameters map cannot be null.");
        }
        if (outputFile == null) {
            throw new IllegalArgumentException("Output path cannot be null.");
        }
        if (!outputFile.toString().endsWith(".pdf")) {
            throw new IllegalArgumentException("Output filename must end with .pdf");
        }

        reportRunner.exportPdf(templateResourcePath, rows, parameters, outputFile);
    }
}
