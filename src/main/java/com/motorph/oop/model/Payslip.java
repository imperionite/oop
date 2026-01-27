package com.motorph.oop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.motorph.oop.util.TaxConstants;

/**
 * Represents a payroll result for a specific employee and pay period.
 * Acts primarily as a data holder for computed salary values.
 */
public class Payslip {

    // Identifiers and payroll context
    private String payslipNo;
    private String employeeId;
    private String employeeName;
    private String payPeriod;
    private double totalHours;

    // Salary components
    private BigDecimal basePay;
    private BigDecimal grossSalary;
    private BigDecimal totalBenefits;

    // Deduction breakdown
    private BigDecimal sssDeduction;
    private BigDecimal philhealthDeduction;
    private BigDecimal pagibigDeduction;
    private BigDecimal taxDeduction;
    private BigDecimal totalDeductions;

    // Final computed pay
    private BigDecimal netPay;

    /**
     * Constructs a payslip associated with a specific employee.
     */
    public Payslip(String employeeId, String employeeName) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
    }

    // Standard setters for payroll population
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public void setTotalHours(double totalHours) {
        this.totalHours = totalHours;
    }

    public void setBasePay(BigDecimal basePay) {
        this.basePay = basePay;
    }

    public void setGrossSalary(BigDecimal grossSalary) {
        this.grossSalary = grossSalary;
    }

    public void setTotalBenefits(BigDecimal totalBenefits) {
        this.totalBenefits = totalBenefits;
    }

    public void setSssDeduction(BigDecimal sssDeduction) {
        this.sssDeduction = sssDeduction;
    }

    public void setPhilhealthDeduction(BigDecimal philhealthDeduction) {
        this.philhealthDeduction = philhealthDeduction;
    }

    public void setPagibigDeduction(BigDecimal pagibigDeduction) {
        this.pagibigDeduction = pagibigDeduction;
    }

    public void setTaxDeduction(BigDecimal taxDeduction) {
        this.taxDeduction = taxDeduction;
    }

    public void setTotalDeductions(BigDecimal totalDeductions) {
        this.totalDeductions = totalDeductions;
    }

    public void setNetPay(BigDecimal netPay) {
        this.netPay = netPay;
    }

    // Standard getters
    public String getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public double getTotalHours() {
        return totalHours;
    }

    public BigDecimal getBasePay() {
        return basePay;
    }

    public BigDecimal getGrossSalary() {
        return grossSalary;
    }

    public BigDecimal getTotalBenefits() {
        return totalBenefits;
    }

    public BigDecimal getSssDeduction() {
        return sssDeduction;
    }

    public BigDecimal getPhilhealthDeduction() {
        return philhealthDeduction;
    }

    public BigDecimal getPagibigDeduction() {
        return pagibigDeduction;
    }

    public BigDecimal getTaxDeduction() {
        return taxDeduction;
    }

    public BigDecimal getTotalDeductions() {
        return totalDeductions;
    }

    public BigDecimal getNetPay() {
        return netPay;
    }

    public String getPayslipNo() {
        return payslipNo;
    }

    public void setPayslipNo(String payslipNo) {
        this.payslipNo = payslipNo;
    }

    public String getPayPeriod() {
        return payPeriod;
    }

    public void setPayPeriod(String payPeriod) {
        this.payPeriod = payPeriod;
    }

    /**
     * Computes the daily rate based on employee employment type.
     */
    public BigDecimal getDailyRate(Employee emp) {
        if ("Regular".equalsIgnoreCase(emp.getStatus())) {
            return emp.getBasicSalary()
                    .divide(BigDecimal.valueOf(TaxConstants.WORK_DAYS_PER_MONTH), 2, RoundingMode.HALF_UP);
        }
        return emp.getHourlyRate().multiply(BigDecimal.valueOf(TaxConstants.HOURS_PER_DAY));
    }
}
