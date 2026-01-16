package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.util.TaxConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * ASSIGNED TASK: Payroll Computation Logic
 *
 * Responsibility:
 * - Compute gross salary
 * - Apply government deductions
 * - Apply withholding tax
 * - Implements IPayrollService
 * - Calculates employee net pay (Gross Pay - Deductions)
 * - Generates Payslip object
 *
 * Team Member Instructions:
 * 1. Read the IPayrollService interface carefully.
 * 2. Implement the calculateNetPay() method.
 * 3. Use TaxConstants for all deduction and tax calculations.
 * 4. Do NOT access CSVs or UI in this class.
 *
 * Hints:
 * - Use helper methods to calculate:
 *   1. SSS deduction
 *   2. PhilHealth deduction
 *   3. Pag-IBIG deduction
 *   4. Withholding tax
 * - Helper methods are optional but recommended for readability.
 * - Use BigDecimal for all monetary calculations to avoid rounding errors.
 *
 * Allowed Calls:
 * - Employee getters (getBasicSalary(), getHourlyRate(), etc.)
 * - TaxConstants for rates
 * - BigDecimal math
 * 
 *  * IMPORTANT:
 * - Do NOT access UI or DAO classes
 * - Use TaxConstants ONLY for deduction values
 * - Use BigDecimal for ALL monetary values
 */
public class PayrollServiceImpl implements IPayrollService {

    @Override
    public Payslip calculateNetPay(Employee employee, double hoursWorked) {

        // TODO 1: Validate inputs
        // - employee must not be null
        // - hoursWorked must be >= 0
        // Throw IllegalArgumentException if invalid

        // TODO 2: Convert hoursWorked to BigDecimal
        // Hint: Avoid using double for calculations

        // TODO 3: Compute Gross Pay
        // Hint:
        // - Use employee.getHourlyRate()
        // - grossPay = hourlyRate * hoursWorked

        // TODO 4: Compute Government Contributions
        // Required deductions:
        // - SSS
        // - PhilHealth
        // - Pag-IBIG
        //
        // Hint:
        // - Use TaxConstants
        // - Apply caps where applicable

        // TODO 5: Compute Withholding Tax
        // Hint:
        // - Apply simplified TRAIN tax logic
        // - Use monthly thresholds from TaxConstants

        // TODO 6: Compute Net Pay
        // netPay = grossPay - totalDeductions

        // TODO 7: Construct Payslip
        // Populate:
        // - Employee name
        // - Gross salary
        // - Total deductions
        // - Net pay

        // NOTE:
        // - Round monetary values to 2 decimal places
        // - Use RoundingMode.HALF_UP

        throw new UnsupportedOperationException("Not yet implemented");
    }

    /* ==========================
       HELPER METHODS (OPTIONAL)
       ========================== */

    // You MAY create private helper methods if it improves clarity
    // Example:
    // private BigDecimal computeSSS(BigDecimal grossPay) { ... }
}
