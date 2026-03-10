package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class EmployeeSalaryCalculator {

    private static final BigDecimal DEFAULT_ALLOWANCE = new BigDecimal("500");
    private static final BigDecimal SEMI_MONTHLY_DIVISOR = new BigDecimal("2");
    private static final BigDecimal PHILIPPINE_HOURS_MONTH = new BigDecimal("173.33"); // PH standard: 2080hrs/12mos

    public static void applyDefaultsAndCalculations(Employee employee, boolean isAddMode) {
        BigDecimal basicSalary = employee.getBasicSalary();

        // Default allowances for ADD mode only
        if (isAddMode) {
            if (employee.getRiceSubsidy() == null || employee.getRiceSubsidy().equals(BigDecimal.ZERO)) {
                employee.setRiceSubsidy(DEFAULT_ALLOWANCE);
            }
            if (employee.getPhoneAllowance() == null || employee.getPhoneAllowance().equals(BigDecimal.ZERO)) {
                employee.setPhoneAllowance(DEFAULT_ALLOWANCE);
            }
            if (employee.getClothingAllowance() == null || employee.getClothingAllowance().equals(BigDecimal.ZERO)) {
                employee.setClothingAllowance(DEFAULT_ALLOWANCE);
            }
        }

        // Gross Semi-monthly = Basic Salary / 2 (confirmed correct)
        if (basicSalary != null && basicSalary.compareTo(BigDecimal.ZERO) > 0 &&
                (employee.getGrossSemiMonthly() == null || employee.getGrossSemiMonthly().equals(BigDecimal.ZERO))) {
            employee.setGrossSemiMonthly(
                    basicSalary.divide(SEMI_MONTHLY_DIVISOR, 2, RoundingMode.HALF_UP));
        }

        // Hourly Rate = Basic Salary / 173.33 (PH standard: 2080 annual hours
        // ÷ 12)
        if (basicSalary != null && basicSalary.compareTo(BigDecimal.ZERO) > 0 &&
                (employee.getHourlyRate() == null || employee.getHourlyRate().equals(BigDecimal.ZERO))) {
            employee.setHourlyRate(
                    basicSalary.divide(PHILIPPINE_HOURS_MONTH, 2, RoundingMode.HALF_UP));
        }
    }
}
