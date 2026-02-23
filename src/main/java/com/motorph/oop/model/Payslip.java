package com.motorph.oop.model;

import java.math.BigDecimal;

public class Payslip {
    private String employeeId;
    private String employeeName;
    private double totalHours;
    private BigDecimal grossSalary; // Total before deductions
    private BigDecimal sssDeduction;
    private BigDecimal philhealthDeduction;
    private BigDecimal pagibigDeduction;
    private BigDecimal taxDeduction;
    private BigDecimal netPay;

    // Default constructor
    public Payslip() {
    }

    // Convenience constructor for our PayrollService
    public Payslip(String employeeId, String employeeName) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        // Initialize money with zero to avoid NullPointer
        this.grossSalary = BigDecimal.ZERO;
        this.sssDeduction = BigDecimal.ZERO;
        this.philhealthDeduction = BigDecimal.ZERO;
        this.pagibigDeduction = BigDecimal.ZERO;
        this.taxDeduction = BigDecimal.ZERO;
        this.netPay = BigDecimal.ZERO;
    }

    // --- YOUR GENERATED GETTERS AND SETTERS WILL GO HERE ---
    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public double getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(double totalHours) {
        this.totalHours = totalHours;
    }

    public BigDecimal getGrossSalary() {
        return grossSalary;
    }

    public void setGrossSalary(BigDecimal grossSalary) {
        this.grossSalary = grossSalary;
    }

    public BigDecimal getSssDeduction() {
        return sssDeduction;
    }

    public void setSssDeduction(BigDecimal sssDeduction) {
        this.sssDeduction = sssDeduction;
    }

    public BigDecimal getPhilhealthDeduction() {
        return philhealthDeduction;
    }

    public void setPhilhealthDeduction(BigDecimal philhealthDeduction) {
        this.philhealthDeduction = philhealthDeduction;
    }

    public BigDecimal getPagibigDeduction() {
        return pagibigDeduction;
    }

    public void setPagibigDeduction(BigDecimal pagibigDeduction) {
        this.pagibigDeduction = pagibigDeduction;
    }

    public BigDecimal getTaxDeduction() {
        return taxDeduction;
    }

    public void setTaxDeduction(BigDecimal taxDeduction) {
        this.taxDeduction = taxDeduction;
    }

    public BigDecimal getNetPay() {
        return netPay;
    }

    public void setNetPay(BigDecimal netPay) {
        this.netPay = netPay;
    }
}