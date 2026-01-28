package com.motorph.oop.model;

import com.motorph.oop.util.TaxConstants;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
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
        
        // Get the employee's status
        String status = emp.getStatus();
        
        // Check if the status indicates probationary
        // Using equalsIgnoreCase to handle case variations
        if (status != null && status.equalsIgnoreCase("probationary")) {
            // For probationary employees: hourly rate × hours worked
            BigDecimal hourlyRate = emp.getHourlyRate();
            return hourlyRate.multiply(BigDecimal.valueOf(hours))
                             .setScale(2, RoundingMode.HALF_UP);
        } else {
            // For regular employees: return full basic salary
            return emp.getBasicSalary().setScale(2, RoundingMode.HALF_UP);
        }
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
        
        // Get the employee's basic salary
        BigDecimal basicSalary = emp.getBasicSalary();
        
        // Calculate each deduction using TaxConstants
        BigDecimal sssDeduction = TaxConstants.calculateSSS(basicSalary);
        BigDecimal philhealthDeduction = TaxConstants.calculatePhilHealth(basicSalary);
        BigDecimal pagibigDeduction = TaxConstants.calculatePagIBIG(basicSalary);
        BigDecimal withholdingTax = TaxConstants.calculateTax(basicSalary);
        
        // Add all deductions together
        BigDecimal totalDeductions = sssDeduction
            .add(philhealthDeduction)
            .add(pagibigDeduction)
            .add(withholdingTax);
        
        return totalDeductions.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateDailyRate(Employee emp) {
        /**
         * TODO:
         * - Use the default daily rate logic
         * - Delegate directly to the base Employee implementation
         */
        // Use the base Employee implementation
        return super.calculateDailyRate(emp);
    }

    @Override
    public int getDaysWorked(double payrollHours) {
        /**
         * TODO:
         * - Use the base Employee logic for converting hours to days
         */
        // Use the base Employee implementation
        return super.getDaysWorked(payrollHours);
    }
}