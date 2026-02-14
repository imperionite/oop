package com.motorph.oop.model;

import java.math.BigDecimal;
import com.motorph.oop.util.TaxConstants;

/**
 * HR-specific employee type with customized payroll computation rules.
 * Demonstrates method overriding for role-based payroll behavior.
 */
public class HRUser extends Employee {

    @Override
    public BigDecimal calculateGrossSalary(Employee emp, double hours) {
        // Probationary employees are paid hourly; others receive full basic salary
        if (emp.getStatus().toLowerCase().contains("probationary")) {
            return emp.getHourlyRate().multiply(BigDecimal.valueOf(hours));
        }
        return emp.getBasicSalary();
    }

    @Override
    public BigDecimal calculateDeductions(Employee emp) {
        // Calculates statutory deductions using centralized tax rules
        BigDecimal gross = emp.getBasicSalary();
        BigDecimal sss = TaxConstants.calculateSSS(gross);
        BigDecimal ph = TaxConstants.calculatePhilHealth(gross);
        BigDecimal pagibig = TaxConstants.calculatePagIBIG(gross);
        BigDecimal tax = TaxConstants.calculateTax(gross);
        return sss.add(ph).add(pagibig).add(tax);
    }

    // Uses default daily rate computation from Employee
    @Override
    public BigDecimal calculateDailyRate(Employee emp) {
        return super.calculateDailyRate(emp);
    }

    // Uses default workday conversion logic
    @Override
    public int getDaysWorked(double payrollHours) {
        return super.getDaysWorked(payrollHours);
    }
}
