package com.motorph.oop.tests;

import com.motorph.oop.service.AttendanceReportService;
import com.motorph.oop.service.EmployeeReportService;
import com.motorph.oop.service.LeaveReportService;
import com.motorph.oop.service.ReportExportService;
import com.motorph.oop.service.PayrollReportService;
import com.motorph.oop.model.PayrollReportRow;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class ReportingSmokeTest {

    @Test
    void reportServicesCanBeCreated() {
        assertNotNull(new ReportExportService());
        assertNotNull(new EmployeeReportService());
        assertNotNull(new AttendanceReportService());
        assertNotNull(new LeaveReportService());

        // TASK 3 ADDITION
        assertNotNull(new PayrollReportService());
    }

    // TASK 3 NEW TEST (Payroll Report Coverage)
    @Test
    void payrollReportRowsCanBeGenerated() {

        PayrollReportService service = new PayrollReportService();

        List<PayrollReportRow> rows =
                service.generatePayrollReportRows("Monthly", "1");

        assertNotNull(rows, "Payroll report rows should not be null");

        // Optional safety check (only if data exists)
        if (!rows.isEmpty()) {
            PayrollReportRow row = rows.get(0);

            assertNotNull(row.getEmployeeNumber(), "Employee number missing");
            assertNotNull(row.getEmployeeName(), "Employee name missing");
            assertNotNull(row.getNetPay(), "Net pay missing");
        }
    }

    @Disabled("TODO: Enable after all JasperReports templates and exports are implemented.")
    @Test
    void reportingWorkflowExportsAllCoreReports() {
        // TODO: Generate employee, attendance, leave, payroll, and payslip PDFs.
    }
}