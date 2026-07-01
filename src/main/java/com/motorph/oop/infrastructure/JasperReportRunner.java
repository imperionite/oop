package com.motorph.oop.infrastructure;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class JasperReportRunner {

    public void exportPdf(String templateResourcePath,
            Collection<?> rows,
            Map<String, Object> parameters,
            Path outputFile) {

        if (outputFile == null) {
            throw new IllegalArgumentException("Output file cannot be null.");
        }

        try {
            // Ensure directory exists
            Path parent = outputFile.getParent();
            if (parent != null && Files.notExists(parent)) {
                Files.createDirectories(parent);
            }

            JasperPrint jasperPrint = generateReport(
                    templateResourcePath,
                    rows,
                    parameters);

            System.out.println("Exporting PDF to: " + outputFile.toAbsolutePath());
            System.out.println("Working directory: " + System.getProperty("user.dir"));

            JasperExportManager.exportReportToPdfFile(
                    jasperPrint,
                    outputFile.toString());

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to export PDF: " + e.getMessage(), e);
        }
    }

    public JasperPrint generateReport(String templateResourcePath,
            Collection<?> rows,
            Map<String, Object> parameters) {

        if (templateResourcePath == null || templateResourcePath.isBlank()) {
            throw new IllegalArgumentException("Template path cannot be null or blank.");
        }

        if (rows == null) {
            throw new IllegalArgumentException("Rows cannot be null.");
        }

        if (parameters == null) {
            parameters = new HashMap<>();
        }

        try (InputStream templateStream = getClass()
                .getClassLoader()
                .getResourceAsStream(templateResourcePath)) {

            if (templateStream == null) {
                throw new IllegalArgumentException(
                        "Template not found in resources: " + templateResourcePath);
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(templateStream);

            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(rows);

            return JasperFillManager.fillReport(
                    jasperReport,
                    new HashMap<>(parameters),
                    dataSource);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to generate report: " + e.getMessage(), e);
        }
    }
}