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

    public Payslip(String employeeId, String employeeName) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
    }

    // Existing getters/setters...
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
}
