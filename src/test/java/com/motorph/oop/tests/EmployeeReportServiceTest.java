package com.motorph.oop.tests;

import com.motorph.oop.model.Employee;
import com.motorph.oop.service.EmployeeReportService;
import com.motorph.oop.service.EmployeeReportService.EmployeeDirectoryRow;
import com.motorph.oop.service.EmployeeService;
import com.motorph.oop.service.ReportExportService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class EmployeeReportServiceTest {

    @Test
    void employeeReportServiceCanBeCreated() {
        assertNotNull(new EmployeeReportService());
    }

    @Test
    void buildRowsMapsEmployeesToDirectoryRows() {
        EmployeeService employeeService = mock(EmployeeService.class);
        ReportExportService exportService = mock(ReportExportService.class);
        EmployeeReportService service = new EmployeeReportService(employeeService, exportService);

        when(employeeService.getAllEmployees()).thenReturn(List.of(employee(
                "10001",
                "Manuel III",
                "Garcia",
                "Chief Executive Officer",
                "Regular",
                "NULL",
                "Valero Carpark Building Valero Street 1227, Makati City",
                "966-860-270")));

        List<EmployeeDirectoryRow> rows = service.buildRows();

        assertEquals(1, rows.size());
        EmployeeDirectoryRow row = rows.get(0);
        assertAll(
                () -> assertEquals("10001", row.getEmployeeNumber()),
                () -> assertEquals("Manuel III Garcia", row.getFullName()),
                () -> assertEquals("Chief Executive Officer", row.getPosition()),
                () -> assertEquals("Regular", row.getStatus()),
                () -> assertEquals("NULL", row.getSupervisor()),
                () -> assertEquals("Valero Carpark Building Valero Street 1227, Makati City", row.getAddress()),
                () -> assertEquals("966-860-270", row.getPhoneNumber()));
    }

    @Test
    void buildRowsReturnsEmptyListWhenNoEmployeesExist() {
        EmployeeService employeeService = mock(EmployeeService.class);
        ReportExportService exportService = mock(ReportExportService.class);
        EmployeeReportService service = new EmployeeReportService(employeeService, exportService);

        when(employeeService.getAllEmployees()).thenReturn(List.of());

        assertTrue(service.buildRows().isEmpty());
    }

    @Disabled("TODO: Enable after JasperReportRunner and employee test data are implemented.")
    @Test
    void exportsEmployeeDirectoryPdf() {
        EmployeeReportService service = new EmployeeReportService();
        service.exportDirectoryPdf(Path.of("target/report-tests/employee-directory.pdf"));
    }

    private Employee employee(String employeeNumber,
                              String firstName,
                              String lastName,
                              String position,
                              String status,
                              String supervisor,
                              String address,
                              String phoneNumber) {
        Employee employee = new Employee();
        employee.setEmployeeNumber(employeeNumber);
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setPosition(position);
        employee.setStatus(status);
        employee.setSupervisor(supervisor);
        employee.setAddress(address);
        employee.setPhoneNumber(phoneNumber);
        return employee;
    }
}
