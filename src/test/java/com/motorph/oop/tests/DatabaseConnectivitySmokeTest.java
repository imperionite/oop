package com.motorph.oop.tests;

import static org.junit.jupiter.api.Assertions.*;

import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.List;

class DatabaseConnectivitySmokeTest {

    private H2EmployeeDao employeeDao;

    private static final String TEST_EMPLOYEE = "TEST-19999";

    @BeforeEach
    void setUp() {
        employeeDao = new H2EmployeeDao();
        cleanDatabase();
    }

    @AfterEach
    void cleanUp() {
        cleanDatabase();
    }

    private void cleanDatabase() {
        try {

            employeeDao.deleteEmployee(TEST_EMPLOYEE);
        } catch (Exception ignored) {
           
        }
    }

    @Test
    void testDatabaseConnection() {
        List<Employee> employees = employeeDao.getAllEmployees();
        assertNotNull(employees);
    }

    @Test
    void testEmployeeDataPersistence() {
        Employee emp = new Employee();
        emp.setEmployeeNumber(TEST_EMPLOYEE);

        employeeDao.addEmployee(emp);

        List<Employee> employees = employeeDao.getAllEmployees();
        assertTrue(
                employees.stream().anyMatch(e -> TEST_EMPLOYEE.equals(e.getEmployeeNumber())));
    }

    @Test
    void testUpdateEmployeeData() {
        Employee emp = new Employee();
        emp.setEmployeeNumber(TEST_EMPLOYEE);
        emp.setBasicSalary(BigDecimal.valueOf(50000));

        employeeDao.addEmployee(emp);

        emp.setBasicSalary(BigDecimal.valueOf(55000));
        employeeDao.updateEmployee(emp);

        Employee updated = employeeDao.findById(TEST_EMPLOYEE);

        assertNotNull(updated);
        assertEquals(
                BigDecimal.valueOf(55000).setScale(2),
                updated.getBasicSalary().setScale(2));
    }

    @Test
    void testDeleteEmployeeData() {
        Employee emp = new Employee();
        emp.setEmployeeNumber(TEST_EMPLOYEE);

        employeeDao.addEmployee(emp);
        employeeDao.deleteEmployee(TEST_EMPLOYEE);

        Employee deleted = employeeDao.findById(TEST_EMPLOYEE);

        assertNull(deleted);
    }
}