package com.motorph.oop.tests;

import com.motorph.oop.dao.EmployeeDaoInterface;
import com.motorph.oop.model.Employee;
import com.motorph.oop.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class EmployeeServiceTest {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceTest.class);

    @Test
    void testEmployeeServiceCreation() {
        logger.info("Testing EmployeeService creation");
        EmployeeService service = new EmployeeService();

        assertNotNull(service);
        logger.info("EmployeeService created successfully");
    }

    @Test
    void testGetAllEmployeesReturnsList() throws Exception {
        logger.info("Testing getAllEmployees");
        Employee employee = new Employee();
        employee.setEmployeeNumber("10001");

        EmployeeDaoInterface employeeDao = mock(EmployeeDaoInterface.class);
        when(employeeDao.getAllEmployees()).thenReturn(List.of(employee));

        EmployeeService service = new EmployeeService();
        useEmployeeDao(service, employeeDao);
        List<Employee> employees = service.getAllEmployees();

        assertNotNull(employees);
        assertEquals(1, employees.size());
        logger.info("Employees retrieved: {}", employees.size());
    }

    @Test
    void testFindEmployeeByIdForMissingEmployee() throws Exception {
        logger.info("Testing findEmployeeById for missing employee");
        EmployeeDaoInterface employeeDao = mock(EmployeeDaoInterface.class);
        when(employeeDao.findById("99999")).thenReturn(null);

        EmployeeService service = new EmployeeService();
        useEmployeeDao(service, employeeDao);
        Employee employee = service.findEmployeeById("99999");

        assertNull(employee);
        logger.info("Missing employee returned null as expected");
    }

    @Test
    void testUpdateEmployeeCallsDao() throws Exception {
        logger.info("Testing updateEmployee");
        Employee employee = new Employee();
        employee.setEmployeeNumber("10001");
        employee.setFirstName("Test");
        employee.setLastName("Employee");

        EmployeeDaoInterface employeeDao = mock(EmployeeDaoInterface.class);
        EmployeeService service = new EmployeeService();
        useEmployeeDao(service, employeeDao);
        service.updateEmployee(employee);

        verify(employeeDao).updateEmployee(employee);
        logger.info("Employee update delegated to DAO");
    }

    private void useEmployeeDao(EmployeeService service, EmployeeDaoInterface employeeDao) throws Exception {
        Field field = EmployeeService.class.getDeclaredField("employeeDao");
        field.setAccessible(true);
        field.set(service, employeeDao);
    }
}
