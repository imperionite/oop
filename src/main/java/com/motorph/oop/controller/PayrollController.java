package com.motorph.oop.controller;

import com.motorph.oop.model.Payslip;
import com.motorph.oop.service.PayrollReportService;
import com.motorph.oop.service.PayrollService;

import java.util.List;

public class PayrollController {
    private final PayrollReportService reportService;
    private final PayrollService payrollService;
    
    public PayrollController() {
        this.reportService = new PayrollReportService();
        this.payrollService = new PayrollService();
    }
    
    public List<Payslip> generatePayrollReport(String type, String period) {
        return reportService.generatePayrollReport(type, period);
    }
    
    public Payslip generatePayslip(String employeeNumber, double hoursWorked) {
        return payrollService.generatePayslip(employeeNumber, hoursWorked);
    }
    
    // BACKWARD COMPATIBILITY (if needed elsewhere)
    public Payslip calculateMonthlyPayroll(String employeeNumber, double hoursWorked) {
        return payrollService.generatePayslip(employeeNumber, hoursWorked);
    }
}
