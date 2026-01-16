package com.motorph.oop.model;

import java.math.BigDecimal;

/**
 * Represents a single payslip for an employee, containing gross pay,
 * deductions,
 * and net pay calculations for a specific pay period.
 * Provides business logic for payslip arithmetic.
 * * * UPDATE NOTE: Added method aliases (setGrossPay, setWithholdingTax)
 * to support PayrollServiceImpl requirements.
 */
public class Payslip {

    // Employee Identification
    private String employeeId;
    private String employeeName;

    // Pay Period Details
    private double totalHours;

    // Compensation Breakdown
    private BigDecimal grossSalary; // Total earnings before deductions
    private BigDecimal sssDeduction; // SSS contribution
    private BigDecimal philhealthDeduction; // PhilHealth contribution
    private BigDecimal pagibigDeduction; // Pag-IBIG contribution
    private BigDecimal taxDeduction; // Withholding tax
    private BigDecimal netPay; // Take-home pay

    /**
     * Default constructor initializes monetary fields to zero.
     * Ensures safe arithmetic operations from object creation.
     */
    public Payslip() {
        initializeMonetaryFields();
    }

    /**
     * Convenience constructor for PayrollService.
     * * @param employeeId unique employee identifier
     * 
     * @param employeeName employee's full name
     */
    public Payslip(String employeeId, String employeeName) {
        validateNotEmpty(employeeId, "Employee ID");
        validateNotEmpty(employeeName, "Employee Name");

        this.employeeId = employeeId.trim();
        this.employeeName = employeeName.trim();
        initializeMonetaryFields();
    }

    /**
     * Calculates total deductions (SSS + PhilHealth + Pag-IBIG + Tax).
     * * @return total deductions as BigDecimal
     */
    public BigDecimal getTotalDeductions() {
        return sssDeduction.add(philhealthDeduction)
                .add(pagibigDeduction)
                .add(taxDeduction);
    }

    /**
     * Validates that net pay calculation is correct.
     * * @return true if net pay matches (gross - deductions)
     */
    public boolean isNetPayValid() {
        BigDecimal calculatedNetPay = grossSalary.subtract(getTotalDeductions());
        return netPay.compareTo(calculatedNetPay) == 0;
    }

    /**
     * Recalculates and sets net pay based on current fields.
     * Member 2 should call this after setting all deductions.
     */
    public void recalculateNetPay() {
        this.netPay = grossSalary.subtract(getTotalDeductions());
    }

    @Override
    public String toString() {
        return String.format("Payslip[ID=%s, Name=%s, Gross=₱%.2f, Net=₱%.2f, Hours=%.1f]",
                employeeId, employeeName,
                grossSalary.doubleValue(), netPay.doubleValue(), totalHours);
    }

    // === GETTERS & SETTERS ===

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        validateNotEmpty(employeeId, "Employee ID");
        this.employeeId = employeeId.trim();
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        validateNotEmpty(employeeName, "Employee Name");
        this.employeeName = employeeName.trim();
    }

    public double getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(double totalHours) {
        if (totalHours < 0 || totalHours > 200) {
            throw new IllegalArgumentException("Total hours must be between 0 and 200");
        }
        this.totalHours = totalHours;
    }

    // === COMPENSATION SETTERS (ALIASED FOR PAYROLL SERVICE) ===

    /** @return gross salary before deductions */
    public BigDecimal getGrossSalary() {
        return grossSalary;
    }

    /**
     * Alias for setGrossSalary to support PayrollServiceImpl.
     * 
     * @param grossPay total earnings
     */
    public void setGrossPay(BigDecimal grossPay) {
        setGrossSalary(grossPay);
    }

    public void setGrossSalary(BigDecimal grossSalary) {
        validateNonNegative(grossSalary, "Gross Salary");
        this.grossSalary = grossSalary != null ? grossSalary : BigDecimal.ZERO;
    }

    /** @return withholding tax amount */
    public BigDecimal getTaxDeduction() {
        return taxDeduction;
    }

    /**
     * Alias for setTaxDeduction to support PayrollServiceImpl.
     * 
     * @param withholdingTax tax amount
     */
    public void setWithholdingTax(BigDecimal withholdingTax) {
        setTaxDeduction(withholdingTax);
    }

    public void setTaxDeduction(BigDecimal taxDeduction) {
        validateNonNegative(taxDeduction, "Tax Deduction");
        this.taxDeduction = taxDeduction != null ? taxDeduction : BigDecimal.ZERO;
    }

    // === STANDARD DEDUCTION SETTERS ===

    public BigDecimal getSssDeduction() {
        return sssDeduction;
    }

    public void setSssDeduction(BigDecimal sssDeduction) {
        validateNonNegative(sssDeduction, "SSS Deduction");
        this.sssDeduction = sssDeduction != null ? sssDeduction : BigDecimal.ZERO;
    }

    public BigDecimal getPhilhealthDeduction() {
        return philhealthDeduction;
    }

    public void setPhilhealthDeduction(BigDecimal philhealthDeduction) {
        validateNonNegative(philhealthDeduction, "PhilHealth Deduction");
        this.philhealthDeduction = philhealthDeduction != null ? philhealthDeduction : BigDecimal.ZERO;
    }

    public BigDecimal getPagibigDeduction() {
        return pagibigDeduction;
    }

    public void setPagibigDeduction(BigDecimal pagibigDeduction) {
        validateNonNegative(pagibigDeduction, "Pag-IBIG Deduction");
        this.pagibigDeduction = pagibigDeduction != null ? pagibigDeduction : BigDecimal.ZERO;
    }

    public BigDecimal getNetPay() {
        return netPay;
    }

    public void setNetPay(BigDecimal netPay) {
        validateNonNegative(netPay, "Net Pay");
        this.netPay = netPay != null ? netPay : BigDecimal.ZERO;
    }

    // === PRIVATE HELPERS ===

    private void initializeMonetaryFields() {
        this.grossSalary = BigDecimal.ZERO;
        this.sssDeduction = BigDecimal.ZERO;
        this.philhealthDeduction = BigDecimal.ZERO;
        this.pagibigDeduction = BigDecimal.ZERO;
        this.taxDeduction = BigDecimal.ZERO;
        this.netPay = BigDecimal.ZERO;
    }

    private void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty");
        }
    }

    private void validateNonNegative(BigDecimal value, String fieldName) {
        if (value != null && value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
    }
}