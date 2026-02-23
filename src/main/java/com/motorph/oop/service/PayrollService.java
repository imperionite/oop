package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payable;
import com.motorph.oop.model.Payslip;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileReader;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class PayrollService {
    private JSONObject config;

    public PayrollService() {
        try {
            FileReader reader = new FileReader("src/main/resources/contributions.json");
            this.config = new JSONObject(new JSONTokener(reader));
        } catch (Exception e) {
            System.err.println("Could not load contributions.json: " + e.getMessage());
        }
    }

    public Payslip calculateMonthlyPayroll(Employee employee, double hoursWorked) {
        Payslip payslip = new Payslip(employee.getEmployeeNumber(), employee.getFullName());

        // POLYMORPHISM: Interface determines pay type automatically
        Payable payableEmployee = employee;

        BigDecimal grossPay;
        if (payableEmployee.isFixedSalary()) {
            grossPay = employee.getBasicSalary();
        } else {
            grossPay = employee.getHourlyRate().multiply(BigDecimal.valueOf(hoursWorked));
        }

        payslip.setGrossSalary(grossPay.setScale(2, RoundingMode.HALF_UP));

        // ALL YOUR EXISTING JSON DEDUCTION LOGIC REMAINS EXACTLY THE SAME
        BigDecimal sss = computeSSS(grossPay);
        BigDecimal philhealth = computePhilHealth(grossPay);
        BigDecimal pagibig = computePagIbig(grossPay);
        BigDecimal tax = computeTax(grossPay);

        payslip.setSssDeduction(sss);
        payslip.setPhilhealthDeduction(philhealth);
        payslip.setPagibigDeduction(pagibig);
        payslip.setTaxDeduction(tax);

        BigDecimal totalDeductions = sss.add(philhealth).add(pagibig).add(tax);
        payslip.setNetPay(grossPay.subtract(totalDeductions).add(employee.getTotalBenefits())
                .setScale(2, RoundingMode.HALF_UP));

        return payslip;
    }

    // JSON table lookups (unchanged)
    private BigDecimal computeSSS(BigDecimal salary) {
        JSONArray sssTable = config.getJSONArray("sss");
        double sal = salary.doubleValue();
        for (int i = 0; i < sssTable.length(); i++) {
            JSONObject bracket = sssTable.getJSONObject(i);
            if (sal <= bracket.getDouble("salaryCap")) {
                return BigDecimal.valueOf(bracket.getDouble("contribution"));
            }
        }
        return new BigDecimal("1350.00");
    }

    private BigDecimal computePhilHealth(BigDecimal salary) {
        JSONArray phTable = config.getJSONArray("philhealth");
        double sal = salary.doubleValue();
        for (int i = 0; i < phTable.length(); i++) {
            JSONObject bracket = phTable.getJSONObject(i);
            if (sal >= bracket.getDouble("minSalary") && sal <= bracket.getDouble("maxSalary")) {
                if (!bracket.isNull("fixedEmployeeContribution")) {
                    return BigDecimal.valueOf(bracket.getDouble("fixedEmployeeContribution"));
                } else {
                    return salary.multiply(BigDecimal.valueOf(bracket.getDouble("rate")))
                            .divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP);
                }
            }
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal computePagIbig(BigDecimal salary) {
        JSONArray pagibigTable = config.getJSONArray("pagibig");
        double sal = salary.doubleValue();
        double contribution = 0;
        for (int i = 0; i < pagibigTable.length(); i++) {
            JSONObject bracket = pagibigTable.getJSONObject(i);
            if (sal <= bracket.getDouble("salaryCap")) {
                contribution = sal * bracket.getDouble("contributionRate");
                break;
            }
        }
        return BigDecimal.valueOf(Math.min(contribution, 200.00)).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal computeTax(BigDecimal taxable) {
        JSONArray taxTable = config.getJSONArray("withholdingTax");
        double ti = taxable.doubleValue();
        for (int i = 0; i < taxTable.length(); i++) {
            JSONObject tier = taxTable.getJSONObject(i);
            if (ti >= tier.getDouble("minTaxableIncome") && ti <= tier.getDouble("maxTaxableIncome")) {
                double tax = tier.getDouble("fixedTax") +
                        ((ti - tier.getDouble("excessOver")) * tier.getDouble("percentageOver"));
                return BigDecimal.valueOf(tax).setScale(2, RoundingMode.HALF_UP);
            }
        }
        return BigDecimal.ZERO;
    }
}
