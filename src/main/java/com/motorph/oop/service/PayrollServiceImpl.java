package com.motorph.oop.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.util.TaxConstants;

public class PayrollServiceImpl implements IPayrollService {

    @Override
    public Payslip calculateNetPay(Employee emp, double hoursWorked) {
        // 1. Initialize a Payslip for the employee
        Payslip slip = new Payslip(emp.getEmployeeNumber(), emp.getFullName());
        
        // Set total hours worked
        slip.setTotalHours(hoursWorked);
        
        // 2. Calculate Gross Pay
        // Gross = Basic Salary + (Hourly Rate * Hours Worked)
        BigDecimal basicSalary = emp.getBasicSalary();
        BigDecimal hourlyRate = emp.getHourlyRate();
        BigDecimal hoursWorkedDecimal = new BigDecimal(String.valueOf(hoursWorked));
        
        // Calculate overtime pay (hourly rate * hours worked)
        BigDecimal overtimePay = hourlyRate.multiply(hoursWorkedDecimal);
        
        // Gross pay = basic salary + overtime pay
        BigDecimal grossPay = basicSalary.add(overtimePay);
        
        // Set gross pay in payslip (using alias method setGrossPay)
        slip.setGrossPay(grossPay);
        
        // 3. Calculate Government Deductions using helper methods
        BigDecimal sssDeduction = calculateSSS(grossPay);
        BigDecimal philHealthDeduction = calculatePhilHealth(grossPay);
        BigDecimal pagIbigDeduction = calculatePagIBIG(grossPay);
        
        // Set deductions in payslip
        slip.setSssDeduction(sssDeduction);
        slip.setPhilhealthDeduction(philHealthDeduction);
        slip.setPagibigDeduction(pagIbigDeduction);
        
        // 4. Calculate Taxable Income and Withholding Tax
        // Taxable Income = Gross Pay - Total Government Deductions
        BigDecimal totalGovDeductions = sssDeduction
            .add(philHealthDeduction)
            .add(pagIbigDeduction);
        BigDecimal taxableIncome = grossPay.subtract(totalGovDeductions);
        
        // Calculate withholding tax based on taxable income
        BigDecimal withholdingTax = calculateTax(taxableIncome);
        
        // Set tax deduction (using alias method setWithholdingTax)
        slip.setWithholdingTax(withholdingTax);
        
        // 5. Recalculate net pay using the payslip's own method
        slip.recalculateNetPay();
        
        return slip;
    }

    // ============================
    // Helper Methods
    // ============================
    
    private BigDecimal calculateSSS(BigDecimal salary) {
        // SSS calculation: 4.5% of salary, capped at ₱1,350.00
        // If salary exceeds ₱29,750.00 (SSS_MAX_MSC), use max contribution
        
        // Handle zero or negative salary
        if (salary.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        
        // If salary exceeds maximum MSC, return max contribution
        if (salary.compareTo(TaxConstants.SSS_MAX_MSC) > 0) {
            return TaxConstants.SSS_MAX_CONTRIBUTION.setScale(2, RoundingMode.HALF_UP);
        }
        
        // Calculate 4.5% of salary
        BigDecimal sssContribution = salary.multiply(TaxConstants.SSS_EMPLOYEE_RATE);
        
        // Cap at maximum contribution
        if (sssContribution.compareTo(TaxConstants.SSS_MAX_CONTRIBUTION) > 0) {
            return TaxConstants.SSS_MAX_CONTRIBUTION.setScale(2, RoundingMode.HALF_UP);
        }
        
        return sssContribution.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculatePhilHealth(BigDecimal salary) {
        // PhilHealth calculation: Employee pays 2.5% of salary
        // Minimum: ₱250.00, Maximum: ₱2,500.00
        
        // Handle zero or negative salary
        if (salary.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        
        // Calculate 2.5% of salary
        BigDecimal philHealthContribution = salary.multiply(TaxConstants.PHILHEALTH_EMPLOYEE_RATE);
        
        // Apply minimum cap
        if (philHealthContribution.compareTo(TaxConstants.PHILHEALTH_MIN_CONTRIB) < 0) {
            return TaxConstants.PHILHEALTH_MIN_CONTRIB.setScale(2, RoundingMode.HALF_UP);
        }
        
        // Apply maximum cap
        if (philHealthContribution.compareTo(TaxConstants.PHILHEALTH_MAX_CONTRIB) > 0) {
            return TaxConstants.PHILHEALTH_MAX_CONTRIB.setScale(2, RoundingMode.HALF_UP);
        }
        
        return philHealthContribution.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculatePagIBIG(BigDecimal salary) {
        // Pag-IBIG calculation: Employee pays 2% of salary, capped at ₱200.00
        
        // Handle zero or negative salary
        if (salary.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        
        // Calculate 2% of salary
        BigDecimal pagIbigContribution = salary.multiply(TaxConstants.PAGIBIG_RATE);
        
        // Cap at maximum contribution
        if (pagIbigContribution.compareTo(TaxConstants.PAGIBIG_MAX_CONTRIB) > 0) {
            return TaxConstants.PAGIBIG_MAX_CONTRIB.setScale(2, RoundingMode.HALF_UP);
        }
        
        return pagIbigContribution.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateTax(BigDecimal taxableIncome) {
        // Implement TRAIN Law tax brackets based on provided constants
        
        // Handle zero or negative income
        if (taxableIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        
        // Bracket 1: 0 - 20,833 (0%)
        if (taxableIncome.compareTo(TaxConstants.TAX_THRESHOLD_1) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        
        // Bracket 2: 20,833 - 33,332 (15% of excess over 20,833)
        else if (taxableIncome.compareTo(TaxConstants.TAX_THRESHOLD_2) <= 0) {
            BigDecimal excess = taxableIncome.subtract(TaxConstants.TAX_THRESHOLD_1);
            BigDecimal tax = excess.multiply(TaxConstants.TAX_RATE_2);
            return tax.setScale(2, RoundingMode.HALF_UP);
        }
        
        // Bracket 3: 33,333 - 66,666 (1,875 + 20% of excess over 33,333)
        else if (taxableIncome.compareTo(TaxConstants.TAX_THRESHOLD_3) <= 0) {
            BigDecimal excess = taxableIncome.subtract(TaxConstants.TAX_THRESHOLD_2);
            BigDecimal tax = TaxConstants.TAX_BASE_3.add(
                excess.multiply(TaxConstants.TAX_RATE_3)
            );
            return tax.setScale(2, RoundingMode.HALF_UP);
        }
        
        // Bracket 4: 66,667 - 166,666 (8,541.67 + 25% of excess over 66,667)
        else if (taxableIncome.compareTo(TaxConstants.TAX_THRESHOLD_4) <= 0) {
            BigDecimal excess = taxableIncome.subtract(TaxConstants.TAX_THRESHOLD_3);
            BigDecimal tax = TaxConstants.TAX_BASE_4.add(
                excess.multiply(TaxConstants.TAX_RATE_4)
            );
            return tax.setScale(2, RoundingMode.HALF_UP);
        }
        
        // Bracket 5: Over 166,667 
        // Since constants don't include this bracket, use standard TRAIN Law pattern
        else {
            // Calculate tax at the maximum of bracket 4
            BigDecimal maxExcessBracket4 = TaxConstants.TAX_THRESHOLD_4
                                         .subtract(TaxConstants.TAX_THRESHOLD_3);
            BigDecimal taxAtMaxBracket4 = TaxConstants.TAX_BASE_4.add(
                maxExcessBracket4.multiply(TaxConstants.TAX_RATE_4)
            );
            
            // Calculate excess over threshold 4
            BigDecimal excessOverBracket4 = taxableIncome.subtract(TaxConstants.TAX_THRESHOLD_4);
            
            // Use 30% for bracket 5 (standard TRAIN Law rate for this bracket)
            BigDecimal taxRate5 = new BigDecimal("0.30");
            BigDecimal tax = taxAtMaxBracket4.add(
                excessOverBracket4.multiply(taxRate5)
            );
            
            return tax.setScale(2, RoundingMode.HALF_UP);
        }
    }
}