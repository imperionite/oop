package com.motorph.oop.model;

import java.math.BigDecimal;

public class Payslip {
    private String employeeId;
    private String employeeName;

    private BigDecimal grossSalary;
    private BigDecimal sssDeduction;
    private BigDecimal philhealthDeduction;
    private BigDecimal pagibigDeduction;
    private BigDecimal taxDeduction;
    private BigDecimal netPay;
    private double totalHours;

    private String position;
    private String status;
    private BigDecimal basicSalary;

    // New Jasper fields
    private String payslipNumber;
    private String payrollPeriod;
    private String generatedDate;
    private String department;

    private BigDecimal totalBenefits;
    private BigDecimal totalDeductions;

    private String periodStartDate;
    private String periodEndDate;

    private BigDecimal dailyRate;
    private int daysWorked;
    private double overtimeHours;

    private BigDecimal riceSubsidy;
    private BigDecimal phoneAllowance;
    private BigDecimal clothingAllowance;

    public Payslip(String employeeId, String employeeName) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName != null ? employeeName : "";
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public BigDecimal getGrossSalary() {
        return grossSalary != null ? grossSalary : BigDecimal.ZERO;
    }

    public void setGrossSalary(BigDecimal grossSalary) {
        this.grossSalary = grossSalary;
    }

    public BigDecimal getSssDeduction() {
        return sssDeduction != null ? sssDeduction : BigDecimal.ZERO;
    }

    public void setSssDeduction(BigDecimal sssDeduction) {
        this.sssDeduction = sssDeduction;
    }

    public BigDecimal getPhilhealthDeduction() {
        return philhealthDeduction != null ? philhealthDeduction : BigDecimal.ZERO;
    }

    public void setPhilhealthDeduction(BigDecimal philhealthDeduction) {
        this.philhealthDeduction = philhealthDeduction;
    }

    public BigDecimal getPagibigDeduction() {
        return pagibigDeduction != null ? pagibigDeduction : BigDecimal.ZERO;
    }

    public void setPagibigDeduction(BigDecimal pagibigDeduction) {
        this.pagibigDeduction = pagibigDeduction;
    }

    public BigDecimal getTaxDeduction() {
        return taxDeduction != null ? taxDeduction : BigDecimal.ZERO;
    }

    public void setTaxDeduction(BigDecimal taxDeduction) {
        this.taxDeduction = taxDeduction;
    }

    public BigDecimal getNetPay() {
        return netPay != null ? netPay : BigDecimal.ZERO;
    }

    public void setNetPay(BigDecimal netPay) {
        this.netPay = netPay;
    }

    public double getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(double totalHours) {
        this.totalHours = totalHours;
    }

    public String getPosition() {
        return position != null ? position : "";
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getStatus() {
        return status != null ? status : "";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getBasicSalary() {
        return basicSalary != null ? basicSalary : BigDecimal.ZERO;
    }

    public void setBasicSalary(BigDecimal basicSalary) {
        this.basicSalary = basicSalary;
    }

    public String getPayslipNumber() {
        return payslipNumber != null ? payslipNumber : "";
    }

    public void setPayslipNumber(String payslipNumber) {
        this.payslipNumber = payslipNumber;
    }

    public String getPayrollPeriod() {
        return payrollPeriod != null ? payrollPeriod : "";
    }

    public void setPayrollPeriod(String payrollPeriod) {
        this.payrollPeriod = payrollPeriod;
    }

    public String getGeneratedDate() {
        return generatedDate != null ? generatedDate : "";
    }

    public void setGeneratedDate(String generatedDate) {
        this.generatedDate = generatedDate;
    }

    public String getDepartment() {
        return department != null ? department : "";
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public BigDecimal getTotalBenefits() {
        return totalBenefits != null ? totalBenefits : BigDecimal.ZERO;
    }

    public void setTotalBenefits(BigDecimal totalBenefits) {
        this.totalBenefits = totalBenefits;
    }

    public BigDecimal getTotalDeductions() {
        return totalDeductions != null ? totalDeductions : BigDecimal.ZERO;
    }

    public void setTotalDeductions(BigDecimal totalDeductions) {
        this.totalDeductions = totalDeductions;
    }

    public String getPeriodStartDate() {
        return periodStartDate != null ? periodStartDate : "";
    }

    public void setPeriodStartDate(String periodStartDate) {
        this.periodStartDate = periodStartDate;
    }

    public String getPeriodEndDate() {
        return periodEndDate != null ? periodEndDate : "";
    }

    public void setPeriodEndDate(String periodEndDate) {
        this.periodEndDate = periodEndDate;
    }

    public BigDecimal getDailyRate() {
        return dailyRate != null ? dailyRate : BigDecimal.ZERO;
    }

    public void setDailyRate(BigDecimal dailyRate) {
        this.dailyRate = dailyRate;
    }

    public int getDaysWorked() {
        return daysWorked;
    }

    public void setDaysWorked(int daysWorked) {
        this.daysWorked = daysWorked;
    }

    public double getOvertimeHours() {
        return overtimeHours;
    }

    public void setOvertimeHours(double overtimeHours) {
        this.overtimeHours = overtimeHours;
    }

    public BigDecimal getRiceSubsidy() {
        return riceSubsidy != null ? riceSubsidy : BigDecimal.ZERO;
    }

    public void setRiceSubsidy(BigDecimal riceSubsidy) {
        this.riceSubsidy = riceSubsidy;
    }

    public BigDecimal getPhoneAllowance() {
        return phoneAllowance != null ? phoneAllowance : BigDecimal.ZERO;
    }

    public void setPhoneAllowance(BigDecimal phoneAllowance) {
        this.phoneAllowance = phoneAllowance;
    }

    public BigDecimal getClothingAllowance() {
        return clothingAllowance != null ? clothingAllowance : BigDecimal.ZERO;
    }

    public void setClothingAllowance(BigDecimal clothingAllowance) {
        this.clothingAllowance = clothingAllowance;
    }
}