package com.motorph.oop.service;

import com.motorph.oop.model.Employee;

import com.motorph.oop.model.Payslip;

import com.motorph.oop.util.TaxConstants;
import java.math.BigDecimal;

public class PayrollServiceImpl implements IPayrollService {

    @Override
    public Payslip calculateNetPay(Employee emp, double payrollHours, String selectedMonth) {
        Payslip slip = new Payslip(emp.getEmployeeNumber(), emp.getFullName());
        slip.setTotalHours(payrollHours);

        // Probationary with 0 hours → no pay, no deductions, no benefits
        if (payrollHours == 0.0 && !emp.getStatus().toLowerCase().contains("regular")) {
            slip.setBasePay(BigDecimal.ZERO);
            slip.setGrossSalary(BigDecimal.ZERO);
            slip.setTotalBenefits(BigDecimal.ZERO);
            slip.setSssDeduction(BigDecimal.ZERO);
            slip.setPhilhealthDeduction(BigDecimal.ZERO);
            slip.setPagibigDeduction(BigDecimal.ZERO);
            slip.setTaxDeduction(BigDecimal.ZERO);
            slip.setTotalDeductions(BigDecimal.ZERO);
            slip.setNetPay(BigDecimal.ZERO);
            slip.setPayPeriod(selectedMonth);
            slip.setPayslipNo("31-" + selectedMonth.replace(" ", "-"));
            return slip;
        }

        BigDecimal grossSalary;
        if (emp.getStatus().toLowerCase().contains("regular")) {
            // Regular: semi‑monthly (50% of monthly basic salary)
            grossSalary = emp.getBasicSalary().multiply(BigDecimal.valueOf(0.5));
        } else {
            // Probationary: hourly rate × actual hours
            grossSalary = emp.getHourlyRate().multiply(BigDecimal.valueOf(payrollHours));
        }

        // Deductions based on gross salary
        BigDecimal sssDeduction = TaxConstants.calculateSSS(grossSalary);
        BigDecimal philhealthDeduction = TaxConstants.calculatePhilHealth(grossSalary);
        BigDecimal pagibigDeduction = TaxConstants.calculatePagIBIG(grossSalary);
        BigDecimal taxDeduction = TaxConstants.calculateTax(grossSalary);

        BigDecimal totalDeductions = sssDeduction
                .add(philhealthDeduction)
                .add(pagibigDeduction)
                .add(taxDeduction);
        BigDecimal netPay = grossSalary
                .subtract(totalDeductions)
                .add(emp.getTotalBenefits());

        slip.setBasePay(emp.getBasicSalary());
        slip.setGrossSalary(grossSalary);
        slip.setTotalBenefits(emp.getTotalBenefits());
        slip.setSssDeduction(sssDeduction);
        slip.setPhilhealthDeduction(philhealthDeduction);
        slip.setPagibigDeduction(pagibigDeduction);
        slip.setTaxDeduction(taxDeduction);
        slip.setTotalDeductions(totalDeductions);
        slip.setNetPay(netPay);

        slip.setPayPeriod(selectedMonth);
        slip.setPayslipNo("31-" + selectedMonth.replace(" ", "-"));
        return slip;
    }

    @Override
    public int getDaysWorked(double hours) {
        return (int) Math.round(hours / 8.0); // 8-hour workday
    }

}
