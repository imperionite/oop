package com.motorph.oop.model;

import java.math.BigDecimal;

/**
 * TODO:
 * Concrete Employee implementation representing a regular employee.
 *
 * Purpose:
 * - Enforces fixed-salary payroll behavior
 */
public class RegularEmployee extends Employee {

    @Override
    public BigDecimal calculateGrossSalary(Employee emp, double payrollHours) {
        /**
         * TODO:
         * - Ignore hours worked
         * - Always return the employee's basic salary
         */
        return BigDecimal.ZERO;
    }

    @Override
    public int getDaysWorked(double hours) {
        /**
         * TODO:
         * - Convert total hours worked into days
         * - Assume a standard 8-hour workday
         * - Round the result to the nearest whole number
         */
        return 0;
    }
}
