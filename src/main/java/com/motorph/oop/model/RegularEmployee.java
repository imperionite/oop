package com.motorph.oop.model;

import java.math.BigDecimal;

/**
 * Concrete employee type representing regular employees.
 * Overrides payroll behavior to reflect fixed-salary compensation.
 */
public class RegularEmployee extends Employee {

    @Override
    public BigDecimal calculateGrossSalary(Employee emp, double payrollHours) {
        // Regular employees receive full basic salary regardless of hours worked
        return emp.getBasicSalary();
    }

    @Override
    public int getDaysWorked(double hours) {
        // Converts total hours into days using an 8-hour workday
        return (int) Math.round(hours / 8.0);
    }
}
