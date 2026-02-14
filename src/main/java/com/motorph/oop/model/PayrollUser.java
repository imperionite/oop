package com.motorph.oop.model;

import java.math.BigDecimal;
import com.motorph.oop.util.TaxConstants;

/**
 * Payroll-specific employee type.
 * Applies semi-monthly salary computation for regular employees.
 */
public class PayrollUser extends Employee {

    @Override
    public BigDecimal calculateGrossSalary(Employee emp, double hours) {
        // Probationary employees are paid hourly
        if (emp.getStatus().toLowerCase().contains("probationary")) {
            return emp.getHourlyRate().multiply(BigDecimal.valueOf(hours));
        }
        // Regular employees receive half of monthly salary per payroll period
        return emp.getBasicSalary().multiply(BigDecimal.valueOf(0.5));
    }

    @Override
    public BigDecimal calculateDeductions(Employee emp) {
        // Computes statutory deductions based on basic salary
        BigDecimal gross = emp.getBasicSalary();
        BigDecimal sss = TaxConstants.calculateSSS(gross);
        BigDecimal ph = TaxConstants.calculatePhilHealth(gross);
        BigDecimal pagibig = TaxConstants.calculatePagIBIG(gross);
        BigDecimal tax = TaxConstants.calculateTax(gross);
        return sss.add(ph).add(pagibig).add(tax);
    }

    // Delegates daily rate computation to base implementation
    @Override
    public BigDecimal calculateDailyRate(Employee emp) {
        return super.calculateDailyRate(emp);
    }

    // Delegates day conversion logic to base implementation
    @Override
    public int getDaysWorked(double payrollHours) {
        return super.getDaysWorked(payrollHours);
    }
}
