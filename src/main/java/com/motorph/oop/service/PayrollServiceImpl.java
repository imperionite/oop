package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.util.TaxConstants;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * TODO:
 * Payroll service implementation responsible for computing
 * employee compensation and deductions for a given pay period.
 *
 * This class must follow payroll rules defined by the system
 * and produce results consistent with the Payslip model.
 */
public class PayrollServiceImpl implements IPayrollService {

    /**
     * TODO:
     * Calculate and return the payslip for an employee.
     *
     * RESPONSIBILITIES:
     * - Create and populate a Payslip object
     * - Determine gross salary based on employee status
     * - Apply government-mandated deductions
     * - Compute net pay after deductions and benefits
     *
     * CONSTRAINTS:
     * - Payroll rules differ for regular and probationary employees
     * - Monetary values must use BigDecimal
     * - Payslip fields must be fully populated before returning
     *
     * @param emp           employee whose payroll is being processed
     * @param payrollHours  total hours worked in the payroll period
     * @param selectedMonth payroll period identifier
     * @return populated Payslip object
     */
    @Override
    public Payslip calculateNetPay(Employee emp, double payrollHours, String selectedMonth) {

        // TODO: Instantiate a Payslip using employee identification details
        Payslip payslip = new Payslip(emp.getEmployeeNumber(), emp.getFullName());

        // TODO: Set total hours worked on the payslip
        payslip.setTotalHours(payrollHours);

        /*
         * TODO:
         * Handle special payroll conditions, if applicable
         * (e.g., employee status and rendered hours)
         */
        if (emp == null) {
            throw new IllegalArgumentException("Employee must not be null.");
        }
        if (payrollHours < 0) {
            throw new IllegalArgumentException("Payroll hours must not be negative.");
        }
        if (selectedMonth == null || selectedMonth.trim().isEmpty()) {
            throw new IllegalArgumentException("Pay period must not be empty.");
        }        


        /*
         * TODO:
         * Determine gross salary based on employee classification
         * (regular vs probationary)
         */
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


        /*
         * TODO:
         * Compute mandatory deductions using TaxConstants
         */
        BigDecimal monthlyBaseForDeductions = emp.getBasicSalary();

        BigDecimal sss = TaxConstants.calculateSSS(monthlyBaseForDeductions)
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);

        BigDecimal philHealth = TaxConstants.calculatePhilHealth(monthlyBaseForDeductions)
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);

        BigDecimal pagibig = TaxConstants.calculatePagIBIG(monthlyBaseForDeductions)
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);

        BigDecimal tax = TaxConstants.calculateTax(monthlyBaseForDeductions)
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);


        /*
         * TODO:
         * Calculate total deductions and net pay
         */
        BigDecimal totalDeductions = sss
                .add(philHealth)
                .add(pagibig)
                .add(tax)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal netPay = grossSalary
                .subtract(totalDeductions)
                .setScale(2, RoundingMode.HALF_UP);

        /*
         * TODO:
         * Populate all remaining payslip fields:
         * - base pay
         * - gross salary
         * - benefits
         * - individual deductions
         * - total deductions
         * - net pay
         * - pay period
         * - payslip number
         */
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

    /**
     * TODO:
     * Convert rendered work hours into number of days worked.
     *
     * REQUIREMENTS:
     * - Follow company standard hours per workday
     * - Return a whole number of days
     *
     * @param hours total hours worked
     * @return equivalent number of days worked
     */
    @Override
    public int getDaysWorked(double hours) {

        // TODO: Implement conversion from hours to days
       if (hours < 0) {
            throw new IllegalArgumentException("Hours must not be negative.");
        }
        return (int) (hours / TaxConstants.HOURS_PER_DAY);
    }

}
