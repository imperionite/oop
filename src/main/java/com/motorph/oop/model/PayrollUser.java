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

import com.motorph.oop.util.TaxConstants;
import java.math.RoundingMode;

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
        
        if (emp.getStatus() != null
                && emp.getStatus().equalsIgnoreCase("Probationary")){
            
            // Hourly-Based computation
            return emp.getHourlyRate()
                    .multiply(BigDecimal.valueOf(hours))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        
        // Regular employee: semi-monthly salary
        BigDecimal semiMonthlySalary = emp.getBasicSalary()
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        
        emp.setGrossSemiMonthly(semiMonthlySalary);
        
        return semiMonthlySalary;
    }

    @Override
    public BigDecimal calculateDeductions(Employee emp) {
        /**
         * TODO:
         * - Use the employee's basic salary as the base amount
         * - Compute statutory deductions using TaxConstants
         * - Add all deductions and return the total
         */
        BigDecimal basicSalary = emp.getBasicSalary();
        BigDecimal sss = TaxConstants.calculateSSS(basicSalary);
        BigDecimal philHealth = TaxConstants.calculatePhilHealth(basicSalary);
        BigDecimal pagibig = TaxConstants.calculatePagIBIG(basicSalary);
        BigDecimal tax = TaxConstants.calculatePagIBIG(basicSalary);
        
        return sss
                .add(philHealth)
                .add(pagibig)
                .add(tax)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateDailyRate(Employee emp) {
        /**
         * TODO:
         * - Delegate daily rate computation to Employee using TaxConstants
         */
        
        // No additional logic needed
        // PayrollUser uses th same daily rate computation as Employee
        // which already applies TaxConstants and proper rounding.
        return super.calculateDailyRate(emp);
    }

    @Override
    public int getDaysWorked(double payrollHours) {
        /**
         * TODO:
         * - Delegate hours-to-days conversion to Employee using TaxConstants
         */
        
        //Hours-to-days conversion is already centralized in Employee
        //using TaxConstants to avoid duplicated payroll rules.
        return super.getDaysWorked(payrollHours);
    }
}
