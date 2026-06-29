package com.motorph.oop.infrastructure;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Infrastructure wrapper for JasperReports.
 */
public class JasperReportRunner {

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

        // Load template from classpath
        InputStream templateStream = getClass().getClassLoader()
                .getResourceAsStream(templateResourcePath);

        if (templateStream == null) {
            throw new IllegalArgumentException("Template not found: " + templateResourcePath);
        }

        try {
            // Compile the report
            JasperReport jasperReport = JasperCompileManager.compileReport(templateStream);

            // Create data source from rows
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(rows);

            // Fill the report
            JasperPrint jasperPrint = JasperFillManager.fillReport(
                    jasperReport,
                    new HashMap<>(parameters),
                    dataSource);

            // Export to PDF
            JasperExportManager.exportReportToPdfFile(jasperPrint, outputFile.toString());

        } catch (JRException e) {
            throw new RuntimeException("Failed to export PDF report: " + e.getMessage(), e);
        }
    }
}
