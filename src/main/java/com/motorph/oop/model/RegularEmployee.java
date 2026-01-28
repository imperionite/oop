package com.motorph.oop.model;

import java.math.BigDecimal;

/**
 * Concrete Employee implementation representing a regular employee.
 * 
 * Purpose:
 * - Enforces fixed-salary payroll behavior
 * - Regular employees receive their basic salary regardless of hours worked
 */
public class RegularEmployee extends Employee {

    @Override
    public BigDecimal calculateGrossSalary(Employee emp, double payrollHours) {
        /**
         * Regular employees have fixed salary.
         * We ignore the hours worked and just return the basic salary.
         */
        return emp.getBasicSalary();
    }

    @Override
    public int getDaysWorked(double hours) {
        /**
         * Convert hours to days.
         * Standard workday = 8 hours
         * Round to nearest whole number
         */
        double days = hours / 8.0;
        return (int) Math.round(days);
    }
}
