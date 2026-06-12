package com.motorph.oop.tests;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.PayrollReportRow;
import com.motorph.oop.service.AttendanceReportService;
import com.motorph.oop.service.EmployeeReportService;
import com.motorph.oop.service.EmployeeReportService.EmployeeDirectoryRow;
import com.motorph.oop.service.EmployeeService;
import com.motorph.oop.service.LeaveReportService;
import com.motorph.oop.service.PayrollReportService;
import com.motorph.oop.service.ReportExportService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

    @Disabled("Enable after all JasperReports templates and exports are implemented.")
    @Test
    void reportingWorkflowExportsAllCoreReports() {
        // TODO: Generate employee, attendance, leave, payroll, and payslip PDFs.
    }
}
