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
        Payslip payslip = new Payslip(
                employee.getEmployeeNumber(),
                employee.getFullName());

        BigDecimal grossPay = calculateGrossPay(employee, hoursWorked);
        payslip.setGrossSalary(grossPay);

        DeductionCalculator deductions = new DeductionCalculator(config);

        BigDecimal sss = deductions.computeSSS(grossPay);
        BigDecimal philhealth = deductions.computePhilHealth(grossPay);
        BigDecimal pagibig = deductions.computePagIbig(grossPay);
        BigDecimal tax = deductions.computeTax(grossPay);

        payslip.setSssDeduction(sss);
        payslip.setPhilhealthDeduction(philhealth);
        payslip.setPagibigDeduction(pagibig);
        payslip.setTaxDeduction(tax);

        BigDecimal totalDeductions = sss
                .add(philhealth)
                .add(pagibig)
                .add(tax);

        BigDecimal totalBenefits = BenefitCalculator.calculateTotalBenefits(employee);

        payslip.setTotalBenefits(totalBenefits);
        payslip.setTotalDeductions(totalDeductions);

        payslip.setNetPay(
                grossPay.subtract(totalDeductions)
                        .add(totalBenefits)
                        .setScale(2, RoundingMode.HALF_UP));

        payslip.setTotalHours(hoursWorked);
        payslip.setBasicSalary(employee.getBasicSalary());

        return payslip;
    }

    private BigDecimal calculateGrossPay(Employee employee, double hoursWorked) {
        if (isFixedSalaryEmployee(employee)) {
            return employee.getBasicSalary();
        }

        return employee.getHourlyRate()
                .multiply(BigDecimal.valueOf(hoursWorked))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private boolean isFixedSalaryEmployee(Employee employee) {
        return "Regular".equalsIgnoreCase(employee.getStatus());
    }
}