package com.motorph.oop.tests;

import com.motorph.oop.service.AttendanceReportService;
import com.motorph.oop.service.EmployeeReportService;
import com.motorph.oop.service.LeaveReportService;
import com.motorph.oop.service.ReportExportService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ReportingSmokeTest {

    @Test
    void reportServicesCanBeCreated() {
        assertNotNull(new ReportExportService());
        assertNotNull(new EmployeeReportService());
        assertNotNull(new AttendanceReportService());
        assertNotNull(new LeaveReportService());
    }

    @Disabled("TODO: Enable after all JasperReports templates and exports are implemented.")
    @Test
    void reportingWorkflowExportsAllCoreReports() {
        // TODO: Generate employee, attendance, leave, payroll, and payslip PDFs.
    }
}
