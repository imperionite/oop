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
        reportRunner.exportPdf(templateResourcePath, rows, parameters, outputFile);
    }
}
