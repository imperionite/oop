package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PayrollCalculator {
    private final JSONObject config;
    
    public PayrollCalculator(JSONObject config) {
        this.config = config;
    }
    
    public Payslip calculate(Employee employee, double hoursWorked) {
        Payslip payslip = new Payslip(employee.getEmployeeNumber(), employee.getFullName());
        
        // EXACT SAME LOGIC - just extracted
        BigDecimal grossPay = calculateGrossPay(employee, hoursWorked);
        payslip.setGrossSalary(grossPay);
        
        DeductionCalculator deductions = new DeductionCalculator(config);
        payslip.setSssDeduction(deductions.computeSSS(grossPay));
        payslip.setPhilhealthDeduction(deductions.computePhilHealth(grossPay));
        payslip.setPagibigDeduction(deductions.computePagIbig(grossPay));
        payslip.setTaxDeduction(deductions.computeTax(grossPay));
        
        BigDecimal totalDeductions = payslip.getSssDeduction()
                .add(payslip.getPhilhealthDeduction())
                .add(payslip.getPagibigDeduction())
                .add(payslip.getTaxDeduction());
                
        payslip.setNetPay(grossPay.subtract(totalDeductions)
                .add(BenefitCalculator.calculateTotalBenefits(employee))
                .setScale(2, RoundingMode.HALF_UP));
        
        payslip.setTotalHours(hoursWorked);
        return payslip;
    }
    
    private BigDecimal calculateGrossPay(Employee employee, double hoursWorked) {
        if (isFixedSalaryEmployee(employee)) {
            return employee.getBasicSalary();
        }
        return employee.getHourlyRate().multiply(BigDecimal.valueOf(hoursWorked));
    }
    
    private boolean isFixedSalaryEmployee(Employee employee) {
        return "Regular".equalsIgnoreCase(employee.getStatus());
    }
}
