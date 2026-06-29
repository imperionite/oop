package com.motorph.oop.model;

import java.math.BigDecimal;

/**
 * Aggregated payroll totals for a department-level payroll report.
 */
public class DepartmentPayrollReportRow {

    private final String department;
    private final int employeeCount;
    private final double totalHours;
    private final BigDecimal grossPay;
    private final BigDecimal totalDeductions;
    private final BigDecimal totalBenefits;
    private final BigDecimal netPay;

    public DepartmentPayrollReportRow(String department,
                                      int employeeCount,
                                      double totalHours,
                                      BigDecimal grossPay,
                                      BigDecimal totalDeductions,
                                      BigDecimal totalBenefits,
                                      BigDecimal netPay) {
        this.department = department;
        this.employeeCount = employeeCount;
        this.totalHours = totalHours;
        this.grossPay = grossPay;
        this.totalDeductions = totalDeductions;
        this.totalBenefits = totalBenefits;
        this.netPay = netPay;
    }

    public String getDepartment() {
        return department;
    }

    public int getEmployeeCount() {
        return employeeCount;
    }

    public double getTotalHours() {
        return totalHours;
    }

    public BigDecimal getGrossPay() {
        return grossPay;
    }

    public BigDecimal getTotalDeductions() {
        return totalDeductions;
    }

    public BigDecimal getTotalBenefits() {
        return totalBenefits;
    }

    public BigDecimal getNetPay() {
        return netPay;
    }
}
