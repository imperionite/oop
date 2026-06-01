package com.motorph.oop.model;

import java.math.BigDecimal;

/**
 * Report-friendly payroll row for JasperReports data sources.
 */
public class PayrollReportRow {

    private final String employeeNumber;
    private final String employeeName;
    private final String status;
    private final double totalHours;
    private final BigDecimal grossPay;
    private final BigDecimal totalDeductions;
    private final BigDecimal totalBenefits;
    private final BigDecimal netPay;

    public PayrollReportRow(String employeeNumber,
                            String employeeName,
                            String status,
                            double totalHours,
                            BigDecimal grossPay,
                            BigDecimal totalDeductions,
                            BigDecimal totalBenefits,
                            BigDecimal netPay) {
        this.employeeNumber = employeeNumber;
        this.employeeName = employeeName;
        this.status = status;
        this.totalHours = totalHours;
        this.grossPay = grossPay;
        this.totalDeductions = totalDeductions;
        this.totalBenefits = totalBenefits;
        this.netPay = netPay;
    }

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getStatus() {
        return status;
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
