package com.motorph.oop.tests;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.model.Employee;
import com.motorph.oop.service.EmployeeReportService;
import com.motorph.oop.service.EmployeeService;
import com.motorph.oop.service.ReportExportService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class EmployeeReportServiceTest {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeReportServiceTest.class);

    @Test
    void testEmployeeReportServiceCreation() {
        logger.info("Testing EmployeeReportService creation");
        EmployeeReportService service = new EmployeeReportService();

        assertNotNull(service);
        logger.info("EmployeeReportService created successfully");
    }

    @Test
    void testBuildRowsReturnsList() throws Exception {
        logger.info("Testing employee report row retrieval");
        Employee employee = new Employee();
        employee.setEmployeeNumber("10001");

        EmployeeDaoInterface employeeDao = mock(EmployeeDaoInterface.class);
        when(employeeDao.getAllEmployees()).thenReturn(List.of(employee));

        EmployeeService employeeService = new EmployeeService();
        useEmployeeDao(employeeService, employeeDao);
        EmployeeReportService service = new EmployeeReportService(employeeService, new ReportExportService());
        List<Employee> rows = service.buildRows();

        assertNotNull(rows);
        assertEquals(1, rows.size());
        logger.info("Employee report rows retrieved: {}", rows.size());
    }

    private void useEmployeeDao(EmployeeService service, EmployeeDaoInterface employeeDao) throws Exception {
        Field field = EmployeeService.class.getDeclaredField("employeeDao");
        field.setAccessible(true);
        field.set(service, employeeDao);
    }
}
