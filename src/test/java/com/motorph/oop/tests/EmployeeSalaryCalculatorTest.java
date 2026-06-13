package com.motorph.oop.tests;

import com.motorph.oop.model.Employee;
import com.motorph.oop.service.EmployeeSalaryCalculator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeSalaryCalculatorTest {

    @Test
    void shouldApplyDefaultAllowancesInAddMode() {
        Employee employee = new Employee();
        employee.setBasicSalary(new BigDecimal("30000"));

        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, true);

        assertEquals(new BigDecimal("500"), employee.getRiceSubsidy());
        assertEquals(new BigDecimal("500"), employee.getPhoneAllowance());
        assertEquals(new BigDecimal("500"), employee.getClothingAllowance());
    }

    @Test
    void shouldNotApplyDefaultAllowancesInEditMode() {
        Employee employee = new Employee();
        employee.setBasicSalary(new BigDecimal("30000"));

        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, false);

        assertEquals(BigDecimal.ZERO, employee.getRiceSubsidy());
        assertEquals(BigDecimal.ZERO, employee.getPhoneAllowance());
        assertEquals(BigDecimal.ZERO, employee.getClothingAllowance());
    }

    @Test
    void shouldCalculateGrossSemiMonthly() {
        Employee employee = new Employee();
        employee.setBasicSalary(new BigDecimal("30000"));

        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, false);

        assertEquals(
                new BigDecimal("15000.00"),
                employee.getGrossSemiMonthly()
        );
    }

    @Test
    void shouldCalculateHourlyRate() {
        Employee employee = new Employee();
        employee.setBasicSalary(new BigDecimal("30000"));

        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, false);

        assertEquals(
                new BigDecimal("173.08"),
                employee.getHourlyRate()
        );
    }

    @Test
    void shouldNotOverwriteExistingGrossSemiMonthly() {
        Employee employee = new Employee();

        employee.setBasicSalary(new BigDecimal("30000"));
        employee.setGrossSemiMonthly(new BigDecimal("9999.99"));

        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, false);

        assertEquals(
                new BigDecimal("9999.99"),
                employee.getGrossSemiMonthly()
        );
    }

    @Test
    void shouldNotOverwriteExistingHourlyRate() {
        Employee employee = new Employee();

        employee.setBasicSalary(new BigDecimal("30000"));
        employee.setHourlyRate(new BigDecimal("250.00"));

        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, false);

        assertEquals(
                new BigDecimal("250.00"),
                employee.getHourlyRate()
        );
    }

    @Test
    void shouldNotReplaceExistingAllowancesInAddMode() {
        Employee employee = new Employee();

        employee.setBasicSalary(new BigDecimal("30000"));
        employee.setRiceSubsidy(new BigDecimal("1000"));
        employee.setPhoneAllowance(new BigDecimal("1500"));
        employee.setClothingAllowance(new BigDecimal("2000"));

        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, true);

        assertEquals(new BigDecimal("1000"), employee.getRiceSubsidy());
        assertEquals(new BigDecimal("1500"), employee.getPhoneAllowance());
        assertEquals(new BigDecimal("2000"), employee.getClothingAllowance());
    }

    @Test
    void shouldNotCalculateWhenBasicSalaryIsZero() {
        Employee employee = new Employee();

        employee.setBasicSalary(BigDecimal.ZERO);

        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, false);

        assertNull(employee.getGrossSemiMonthly());
        assertEquals(BigDecimal.ZERO, employee.getHourlyRate());
    }

    @Test
    void shouldNotCalculateWhenBasicSalaryIsNull() {
        Employee employee = new Employee();

        employee.setBasicSalary(null);

        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, false);

        assertNull(employee.getGrossSemiMonthly());
        assertEquals(BigDecimal.ZERO, employee.getHourlyRate());
    }

    @Test
    void shouldApplyDefaultsWhenAllowancesAreNull() {
        Employee employee = new Employee();

        employee.setBasicSalary(new BigDecimal("30000"));
        employee.setRiceSubsidy(null);
        employee.setPhoneAllowance(null);
        employee.setClothingAllowance(null);

        EmployeeSalaryCalculator.applyDefaultsAndCalculations(employee, true);

        assertEquals(new BigDecimal("500"), employee.getRiceSubsidy());
        assertEquals(new BigDecimal("500"), employee.getPhoneAllowance());
        assertEquals(new BigDecimal("500"), employee.getClothingAllowance());
    }
}
