package com.motorph.oop.tests;

import com.motorph.oop.controller.AttendanceController;
import com.motorph.oop.controller.EmployeeController;
import com.motorph.oop.controller.LeaveRequestController;
import com.motorph.oop.controller.PayrollController;
import com.motorph.oop.infrastructure.DatabaseSeeder;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.PayrollReportRow;
import com.motorph.oop.service.AttendanceReportService;
import com.motorph.oop.service.EmployeeReportService;
import com.motorph.oop.service.EmployeeReportService.EmployeeDirectoryRow;
import com.motorph.oop.service.EmployeeService;
import com.motorph.oop.service.LeaveReportService;
import com.motorph.oop.service.PayrollReportService;
import com.motorph.oop.service.ReportExportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ReportingSmokeTest {

    @Test
    void reportServicesCanBeCreated() {
        assertNotNull(new ReportExportService());
        assertNotNull(new EmployeeReportService());
        assertNotNull(new AttendanceReportService());
        assertNotNull(new LeaveReportService());
        assertNotNull(new PayrollReportService());
    }

    @Test
    void employeeReportServiceBuildsDirectoryRows() {
        Employee employee = new Employee();
        employee.setEmployeeNumber("10001");
        employee.setFirstName("Manuel III");
        employee.setLastName("Garcia");
        employee.setPosition("Chief Executive Officer");
        employee.setStatus("Regular");

        EmployeeService employeeService = mock(EmployeeService.class);
        when(employeeService.getAllEmployees()).thenReturn(List.of(employee));

        EmployeeReportService service = new EmployeeReportService(
                employeeService,
                mock(ReportExportService.class));

        List<EmployeeDirectoryRow> rows = service.buildRows();

        assertEquals(1, rows.size());
        assertEquals("10001", rows.get(0).getEmployeeNumber());
        assertEquals("Manuel III Garcia", rows.get(0).getFullName());
    }

    @Test
    void payrollReportRowsCanBeGenerated() {
        PayrollReportService service = new PayrollReportService();

        List<PayrollReportRow> rows = service.generatePayrollReportRows("Monthly", "1");

        assertNotNull(rows, "Payroll report rows should not be null");

        if (!rows.isEmpty()) {
            PayrollReportRow row = rows.get(0);

            assertNotNull(row.getEmployeeNumber(), "Employee number missing");
            assertNotNull(row.getEmployeeName(), "Employee name missing");
            assertNotNull(row.getNetPay(), "Net pay missing");
        }
    }

    @Test
    void reportingWorkflowExportsAllCoreReports(@TempDir Path tempDir) throws Exception {
        DatabaseSeeder.seedAllData();

        new EmployeeController().exportEmployeeDirectoryReport(tempDir.resolve("employee-directory.pdf"));
        new AttendanceController().exportAttendanceReportPdf(
                null,
                "ADMIN",
                LocalDate.of(2024, 7, 1),
                LocalDate.of(2024, 7, 31),
                tempDir.resolve("attendance-summary.pdf"));
        new LeaveRequestController().exportLeaveSummaryReportPdf(
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 31),
                tempDir.resolve("leave-summary.pdf"));

        PayrollController payrollController = new PayrollController();
        payrollController.exportMonthlyPayrollReportPdf(7, 2024, tempDir.resolve("payroll-summary.pdf"));
        payrollController.exportDepartmentPayrollReportPdf(7, 2024, tempDir.resolve("department-payroll.pdf"));
        payrollController.exportPayslipPdf("10007", 7, 2024, tempDir.resolve("payslip.pdf"));

        for (String fileName : List.of(
                "employee-directory.pdf",
                "attendance-summary.pdf",
                "leave-summary.pdf",
                "payroll-summary.pdf",
                "department-payroll.pdf",
                "payslip.pdf")) {
            Path output = tempDir.resolve(fileName);
            assertTrue(Files.exists(output), fileName + " was not created");
            assertTrue(Files.size(output) > 0, fileName + " was empty");
        }
    }
}
