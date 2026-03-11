package com.motorph.oop.tests;

import static org.junit.jupiter.api.Assertions.*;

import com.motorph.oop.model.Employee;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class EmployeeSmokeTest {

    @Test
    void testEmployeeCreation() {
        Employee emp = new Employee();
        assertNotNull(emp, "Employee object should be created successfully");
    }

    @Test
    void testEmployeeCreationWithBasicInfo() {
        Employee emp = new Employee("Juan", "Dela Cruz", null, "123 Main St", "123-4567", "HR");

        assertEquals("Juan", emp.getFirstName());
        assertEquals("Dela Cruz", emp.getLastName());
        assertEquals("HR", emp.getPosition());
    }

    @Test
    void testBasicSalaryAssignment() {
        Employee emp = new Employee();
        emp.setBasicSalary(new BigDecimal("20000"));

        assertEquals(new BigDecimal("20000"), emp.getBasicSalary(),
                "Basic salary should be assigned correctly");
    }

    @Test
    void testTotalBenefitsCalculation() {
        Employee emp = new Employee();
        emp.setRiceSubsidy(new BigDecimal("1000"));
        emp.setPhoneAllowance(new BigDecimal("500"));
        emp.setClothingAllowance(new BigDecimal("300"));

        BigDecimal expected = new BigDecimal("1800");

        assertEquals(expected, emp.getTotalBenefits(),
                "Total benefits should equal the sum of allowances");
    }

    @Test
    void testRoleDetection() {
        Employee emp = new Employee("Juan", "Dela Cruz", null, "123 Main St", "123-4567", "IT Support");

        assertEquals("IT", emp.getRole(), "Role should be detected as IT");
    }
}