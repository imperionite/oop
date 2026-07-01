package com.motorph.oop.service;

import com.motorph.oop.infrastructure.JasperReportRunner;

import net.sf.jasperreports.engine.JasperPrint;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Map;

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

        if (templateResourcePath == null || templateResourcePath.isBlank()) {
            throw new IllegalArgumentException("Template path cannot be null.");
        }

        if (rows == null || rows.isEmpty()) {
            throw new IllegalArgumentException("Rows cannot be null or empty.");
        }

        if (parameters == null) {
            throw new IllegalArgumentException("Parameters cannot be null.");
        }

        if (outputFile == null) {
            throw new IllegalArgumentException("Output file cannot be null.");
        }

        reportRunner.exportPdf(templateResourcePath, rows, parameters, outputFile);
    }

    public JasperPrint generateReport(
            String templateResourcePath,
            Collection<?> rows,
            Map<String, Object> parameters) {

        return reportRunner.generateReport(
                templateResourcePath,
                rows,
                parameters);
    }
}