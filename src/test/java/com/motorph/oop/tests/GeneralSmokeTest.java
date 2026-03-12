package com.motorph.oop.tests;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.motorph.oop.dao.H2UserDao;
import com.motorph.oop.dao.H2EmployeeDao;
import com.motorph.oop.model.Employee;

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
        // TODO: Implement mock for userDao.authenticate()
        // TODO: Call method
        // TODO: Assert role
    }

    // Member 1: Test user login failure
    @Test
    void testUserLoginInvalid() {
        // TODO: Implement mock for userDao.authenticate() with invalid credentials
        // TODO: Call method
        // TODO: Assert null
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
        // TODO: Create Employee with ID
        // TODO: Mock employeeDao.findById()
        // TODO: Call method and assert ID matches
    }

    // Member 3: Test employee role determination
    @Test
    void testDetermineRole() {
        // TODO: Create Employee with position
        // TODO: Call getRole() or determineRole()
        // TODO: Assert correct role string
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
        // TODO: Create new Employee
        // TODO: Call getStatus()
        // TODO: Assert "Probationary"
    }

    // Bonus: Employee basic salary assignment
    @Test
    void testBasicSalaryAssignment() {
        // TODO: Create Employee
        // TODO: Set basic salary
        // TODO: Assert salary matches
    }
}