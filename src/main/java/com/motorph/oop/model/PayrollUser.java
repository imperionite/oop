package com.motorph.oop.model;

import java.math.BigDecimal;
import com.motorph.oop.util.TaxConstants;

/**
 * TODO:
 * Specialized Employee type used by Payroll.
 *
 * Purpose:
 * - Applies semi-monthly payroll computation
 * - Differentiates between probationary and regular employees
 */
public class PayrollUser extends Employee {

    @Override
    public BigDecimal calculateGrossSalary(Employee emp, double hours) {
        /**
         * TODO:
         * - Check employee status
         * - If probationary:
         *     • Compute salary using hourly rate × hours worked
         * - Otherwise:
         *     • Compute semi-monthly salary
         *     • This is a fraction of the monthly basic salary
         */
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal calculateDeductions(Employee emp) {
        /**
         * TODO:
         * - Use the employee's basic salary as the base amount
         * - Compute statutory deductions using TaxConstants
         * - Add all deductions and return the total
         */
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal calculateDailyRate(Employee emp) {
        /**
         * TODO:
         * - Delegate daily rate computation to Employee using TaxConstants
         */
        return super.calculateDailyRate(emp);
    }

    @Override
    public int getDaysWorked(double payrollHours) {
        /**
         * TODO:
         * - Delegate hours-to-days conversion to Employee using TaxConstants
         */
        return super.getDaysWorked(payrollHours);
    }
}
