package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import java.math.BigDecimal;

/**
 * Contract for payroll-related calculations.
 * Defines methods for salary, deductions, and work-based computations.
 */
public interface IPayrollContract {

    // Calculates gross salary based on employee data and hours worked
    BigDecimal calculateGrossSalary(Employee emp, double hours);

    // Computes total deductions for an employee
    BigDecimal calculateDeductions(Employee emp);

    // Calculates final net pay for a given payroll period
    BigDecimal calculateNetPay(Employee emp, double hours, String month);

    // Derives the employee's daily rate from salary information
    BigDecimal calculateDailyRate(Employee emp);

    // Converts total payroll hours into equivalent days worked
    int getDaysWorked(double payrollHours);
}
