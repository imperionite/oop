package com.motorph.oop.infrastructure;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Map;

/**
 * Infrastructure wrapper for JasperReports.
 *
 * TODO: Add JasperReports imports and implementation after the Maven
 * dependency is added.
 */
public class JasperReportRunner {

    public void exportPdf(String templateResourcePath,
                          Collection<?> rows,
                          Map<String, Object> parameters,
                          Path outputFile) {
        throw new UnsupportedOperationException(
                "TODO: Implement JasperReports PDF export for " + templateResourcePath);
    }
}
