package com.motorph.oop.tests;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.service.PayrollCalculator;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PayrollCalculatorTest {

    private PayrollCalculator calculator;

    @BeforeEach
    void setUp() {

        JSONObject config = new JSONObject();

        calculator = new PayrollCalculator(config);
    }

    @Test
    void shouldReturnNonNullPayslip() {

        Employee emp = new Employee(
                "Juan",
                "Dela Cruz",
                LocalDate.of(2020, 1, 1),
                "Manila",
                "09171234567",
                "Developer"
        );

        emp.setEmployeeNumber("E001");
        emp.setStatus("Regular");
        emp.setBasicSalary(new BigDecimal("40000"));
        emp.setHourlyRate(new BigDecimal("200"));

        Payslip result = calculator.calculate(emp, 160);

        assertNotNull(result);
        assertEquals("E001", result.getEmployeeId());
    }

    @Test
    void shouldCalculateHourlyEmployee() {

        Employee emp = new Employee(
                "Maria",
                "Santos",
                LocalDate.of(2022, 1, 1),
                "Cebu",
                "09170000000",
                "Developer"
        );

        emp.setEmployeeNumber("E002");
        emp.setStatus("Contractual");
        emp.setHourlyRate(new BigDecimal("200"));

        Payslip result = calculator.calculate(emp, 160);

        assertTrue(result.getGrossSalary().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void shouldCalculateFixedSalaryEmployee() {

        Employee emp = new Employee(
                "Pedro",
                "Reyes",
                LocalDate.of(2021, 1, 1),
                "Quezon City",
                "09998887777",
                "Developer"
        );

        emp.setEmployeeNumber("E003");
        emp.setStatus("Regular");
        emp.setBasicSalary(new BigDecimal("40000"));

        Payslip result = calculator.calculate(emp, 160);

        assertTrue(result.getGrossSalary().compareTo(BigDecimal.ZERO) > 0);
    }
}