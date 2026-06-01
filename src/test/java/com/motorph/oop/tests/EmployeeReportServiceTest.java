package com.motorph.oop.tests;

import com.motorph.oop.service.EmployeeReportService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class EmployeeReportServiceTest {

    @Test
    void employeeReportServiceCanBeCreated() {
        assertNotNull(new EmployeeReportService());
    }

    @Disabled("TODO: Enable after JasperReportRunner and employee test data are implemented.")
    @Test
    void exportsEmployeeDirectoryPdf() {
        EmployeeReportService service = new EmployeeReportService();
        service.exportDirectoryPdf(Path.of("target/report-tests/employee-directory.pdf"));
    }
}
