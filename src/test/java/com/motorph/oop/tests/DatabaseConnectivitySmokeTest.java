package com.motorph.oop.tests;

import static org.junit.jupiter.api.Assertions.*;

import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;

public class DatabaseConnectivitySmokeTest {

    private H2EmployeeDao employeeDao;

    @BeforeEach
    void setUp() {
        // Initialize the DAO object before each test
        employeeDao = new H2EmployeeDao();
    }

    @AfterEach
    void cleanUp() {
        // Clean up the database after each test
        List<Employee> employees = employeeDao.getAllEmployees();
        for (Employee emp : employees) {
            employeeDao.deleteEmployee(emp.getEmployeeNumber());
        }
    }

    @Test
    void testDatabaseConnection() {
        // Ensure a connection to the database and that data retrieval works
        List<Employee> employees = employeeDao.getAllEmployees();
        assertNotNull(employees, "Database connection should be established, and employee list should not be null");
    }

    @Test
    void testEmployeeDataPersistence() {
        // Test adding an employee to the database and retrieving them
        Employee emp = new Employee();
        emp.setEmployeeNumber("19999"); // Make an assigned unique employee number
        employeeDao.addEmployee(emp);

        List<Employee> employees = employeeDao.getAllEmployees();
        assertFalse(employees.isEmpty(), "Employee should be successfully added to the database");
    }

    @Test
    void testUpdateEmployeeData() {
        // Test updating an existing employee in the database
        Employee emp = new Employee();
        emp.setEmployeeNumber("19999");
        emp.setBasicSalary(BigDecimal.valueOf(50000)); // Set initial salary
        employeeDao.addEmployee(emp);

        emp.setBasicSalary(BigDecimal.valueOf(55000)); // Update the salary
        employeeDao.updateEmployee(emp);

        Employee updatedEmp = employeeDao.findById("19999");

        assertNotNull(updatedEmp, "Employee should be found after update");
        assertEquals(BigDecimal.valueOf(55000).setScale(2), updatedEmp.getBasicSalary().setScale(2), 
                "Employee salary should be updated to 55000");
    }

    @Test
    void testDeleteEmployeeData() {
        // Test deleting an employee
        Employee emp = new Employee();
        emp.setEmployeeNumber("19999");
        employeeDao.addEmployee(emp);

        employeeDao.deleteEmployee("19999");
        Employee deletedEmp = employeeDao.findById("19999");

        assertNull(deletedEmp, "Employee should be deleted from the database");
    }
}