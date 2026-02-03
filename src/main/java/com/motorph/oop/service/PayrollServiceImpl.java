package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.util.TaxConstants;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class PayrollServiceImpl implements IPayrollService {

    @Override
    public Payslip calculateNetPay(Employee emp, double payrollHours, String selectedMonth) {

        Payslip payslip = new Payslip(emp.getEmployeeNumber(), emp.getFullName());

        payslip.setTotalHours(payrollHours);

        if (emp == null) {
            throw new IllegalArgumentException("Employee must not be null.");
        }
        if (payrollHours < 0) {
            throw new IllegalArgumentException("Payroll hours must not be negative.");
        }
        if (selectedMonth == null || selectedMonth.trim().isEmpty()) {
            throw new IllegalArgumentException("Pay period must not be empty.");
        }        

        BigDecimal basePay;
        BigDecimal benefits;

        if (emp.getStatus() != null && emp.getStatus().equalsIgnoreCase("Probationary")) {
            // Probationary employees are paid hourly: hourly rate × hours worked
            basePay = emp.getHourlyRate()
                    .multiply(BigDecimal.valueOf(payrollHours))
                    .setScale(2, RoundingMode.HALF_UP);

            // Benefits are differentiated for probationary employees (set to 0 in this implementation)
            benefits = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        } else {
            // Regular employees are paid semi-monthly: monthly basic salary ÷ 2
            basePay = emp.getBasicSalary()
                    .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);

            // Store semi-monthly gross inside employee record if the model supports it
            emp.setGrossSemiMonthly(basePay);

            // Regular employees receive total benefits/allowances
            benefits = emp.getTotalBenefits().setScale(2, RoundingMode.HALF_UP);
        }

        // Gross salary in the payslip represents total earnings for the period (base pay + benefits)
        BigDecimal grossSalary = basePay.add(benefits).setScale(2, RoundingMode.HALF_UP);


        BigDecimal monthlyBaseForDeductions = emp.getBasicSalary();

        BigDecimal sss = TaxConstants.calculateSSS(monthlyBaseForDeductions)
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);

        BigDecimal philHealth = TaxConstants.calculatePhilHealth(monthlyBaseForDeductions)
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);

        BigDecimal pagibig = TaxConstants.calculatePagIBIG(monthlyBaseForDeductions)
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);

        BigDecimal tax = TaxConstants.calculateTax(monthlyBaseForDeductions)
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
      
        // Calculate total deductions and net pay
      
        BigDecimal totalDeductions = sss
                .add(philHealth)
                .add(pagibig)
                .add(tax)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal netPay = grossSalary
                .subtract(totalDeductions)
                .setScale(2, RoundingMode.HALF_UP);

        payslip.setBasePay(basePay);
        payslip.setTotalBenefits(benefits);
        payslip.setGrossSalary(grossSalary);

        payslip.setSssDeduction(sss);
        payslip.setPhilhealthDeduction(philHealth);
        payslip.setPagibigDeduction(pagibig);
        payslip.setTaxDeduction(tax);

        payslip.setTotalDeductions(totalDeductions);
        payslip.setNetPay(netPay);

        payslip.setPayPeriod(selectedMonth);
        payslip.setPayslipNo(selectedMonth + "-" + emp.getEmployeeNumber());

        // TODO: Return the completed Payslip
        return payslip;
    }

    @Override
    public int getDaysWorked(double hours) {

        //Implement conversion from hours to days
       if (hours < 0) {
            throw new IllegalArgumentException("Hours must not be negative.");
        }
        return (int) (hours / TaxConstants.HOURS_PER_DAY);
    }

}
