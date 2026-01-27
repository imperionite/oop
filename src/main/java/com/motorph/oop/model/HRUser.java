package com.motorph.oop.model;

import java.math.BigDecimal;
import com.motorph.oop.util.TaxConstants;

/**
 * TODO:
 * Specialized Employee type used by HR.
 *
 * Purpose:
 * - Applies role-specific payroll rules
 * - Demonstrates method overriding
 */
public class HRUser extends Employee {

    @Override
    public BigDecimal calculateGrossSalary(Employee emp, double hours) {
        /**
         * TODO:
         * - Check the employee's status
         * - If status indicates "probationary":
         *     • Compute salary using hourly rate × hours worked
         * - Otherwise:
         *     • Return the employee's full basic salary
         */
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal calculateDeductions(Employee emp) {
        /**
         * TODO:
         * - Retrieve the employee's basic salary
         * - Use TaxConstants to calculate:
         *     • SSS
         *     • PhilHealth
         *     • Pag-IBIG
         *     • Withholding Tax
         * - Add all deductions together
         * - Return the total deduction amount
         */
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal calculateDailyRate(Employee emp) {
        /**
         * TODO:
         * - Use the default daily rate logic
         * - Delegate directly to the base Employee implementation
         */
        return super.calculateDailyRate(emp);
    }

    @Override
    public int getDaysWorked(double payrollHours) {
        /**
         * TODO:
         * - Use the base Employee logic for converting hours to days
         */
        return super.getDaysWorked(payrollHours);
    }
}
