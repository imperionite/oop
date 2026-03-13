package com.motorph.oop.tests;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.h2.engine.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.motorph.oop.dao.H2UserDao;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Role;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class GeneralSmokeTest {

    @Mock
    H2UserDao userDao;

    @Mock
    H2EmployeeDao employeeDao;

    // Member 1: Test user login success
    @Test
    void testUserLogin() {

        // Mock userDao.authenticate()
        when(userDao.authenticate("admin", "password")).thenReturn("Admin");

        // Call method
        String result = userDao.authenticate("admin", "password");

        // Assert role and not null
        assertNotNull(result);
        assertEquals("Admin", result);
        verify(userDao).authenticate("admin", "password");
        
    }

    // Member 1: Test user login failure
    @Test
    void testUserLoginInvalid() {
        
        // Mock userDao.authenticate() with invalid credentials
        when(userDao.authenticate("invalid", "wrong")).thenReturn(null);

        // Call method
        String result = userDao.authenticate("invalid", "wrong");

        // Assert null
        assertNull(result);
        verify(userDao).authenticate("invalid", "wrong");
    }

    // Member 2: Test retrieving all employees
    @Test
    void testGetAllEmployees() {
        // Create sample employees
        Employee emp1 = new Employee();
        emp1.setEmployeeNumber("10001");
        
        Employee emp2 = new Employee();
        emp2.setEmployeeNumber("10002");
        
        List<Employee> mockEmployees = Arrays.asList(emp1, emp2);
        
        // Mock employeeDao.getAllEmployees()
        when(employeeDao.getAllEmployees()).thenReturn(mockEmployees);
        
        // Call method
        List<Employee> result = employeeDao.getAllEmployees();
        
        // Assert list size and not null
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(employeeDao).getAllEmployees();
    }

    // Member 2: Test adding a new employee
    @Test
    void testAddEmployee() {
        // Create Employee object
        Employee newEmployee = new Employee();
        newEmployee.setEmployeeNumber("10035");
        
        // Mock employeeDao.addEmployee()
        doNothing().when(employeeDao).addEmployee(any(Employee.class));
        
        // Call method
        employeeDao.addEmployee(newEmployee);
        
        // Verify interaction
        verify(employeeDao).addEmployee(newEmployee);
    }

    // Member 3: Test finding employee by ID
    @Test
    void testFindEmployeeById() {
    // Create a sample Employee with specific ID
    Employee employee = new Employee();
    employee.setEmployeeNumber("10001");
    employee.setFirstName("Alecz");
    employee.setLastName("Tulod");
    employee.setPosition("Developer");
    
    // Mock the employeeDao.findById() method
    when(employeeDao.findById("10001")).thenReturn(employee);
    
    // Call the method being tested
    Employee result = employeeDao.findById("10001");
    
    // Assert results
    assertNotNull(result, "Employee should be found");
    assertEquals("10001", result.getEmployeeNumber(), "Employee ID should match");
    assertEquals("Alecz", result.getFirstName(), "First name should match");
    assertEquals("Tulod", result.getLastName(), "Last name should match");
    }

    // Member 3: Test employee role determination
    @Test
    void testDetermineRole() {
    // Test HR role determination
    Employee hrEmployee = new Employee();
    hrEmployee.setPosition("HR Manager");
    assertEquals(Role.HR, hrEmployee.determineRole());
    
    // Test regular employee role determination
    Employee regularEmployee = new Employee();
    regularEmployee.setPosition("Developer");
    assertEquals(Role.EMPLOYEE, regularEmployee.determineRole());
    }

    // Bonus: Employee benefits or salary calculation
    @Test
    void testEmployeeTotalBenefits() {
        // Create Employee
        Employee employee = new Employee();
        
        // Set rice, phone, clothing allowance
        employee.setRiceSubsidy(new BigDecimal("1500"));
        employee.setPhoneAllowance(new BigDecimal("2000"));
        employee.setClothingAllowance(new BigDecimal("1000"));
        
        // Call getTotalBenefits()
        BigDecimal result = employee.getTotalBenefits();
        
        // Assert sum is correct (1500 + 2000 + 1000 = 4500)
        assertNotNull(result);
        assertEquals(new BigDecimal("4500"), result);
    }

    // Bonus: Employee default status
    @Test
    void testDefaultEmployeeStatus() {
    // Create a new Employee without setting status
    Employee employee = new Employee();
    
    // Call getStatus() method
    String status = employee.getStatus();
    
    // Assert default status
    assertEquals("Probationary", status, "New employee should have 'Probationary' status by default");
    assertNotNull(status, "Employee status should not be null");
    }

    // Bonus: Employee basic salary assignment
    @Test
    void testBasicSalaryAssignment() {

        // Create Employee
        Employee employee = new Employee();

        // Set basic salary
        employee.setBasicSalary(new BigDecimal("50000"));

        // Assert salary matches
        assertEquals(new BigDecimal("50000"), employee.getBasicSalary());
    }
}