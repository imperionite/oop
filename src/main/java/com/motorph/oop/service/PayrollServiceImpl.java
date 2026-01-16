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
package com.motorph.oop.service;

import com.motorph.oop.model.Employee;
import com.motorph.oop.model.Payslip;
import com.motorph.oop.util.TaxConstants;
import java.math.BigDecimal;

/**
 * Guided Skeleton for PayrollServiceImpl
 *
 * Purpose:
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
 * Forbidden Calls:
 * - Any file I/O (CSV reading/writing)
 * - UI classes
 */
public class PayrollServiceImpl implements IPayrollService {

    @Override
    public Payslip calculateNetPay(Employee emp, double hoursWorked) {
        // 1. Initialize a Payslip for the employee
        Payslip slip = new Payslip(emp.getEmployeeNumber(), emp.getFullName());

        // 2. Calculate Gross Pay
        // Formula hint: Gross = Basic Salary + (Hourly Rate * Hours Worked)

        // 3. Calculate Deductions using helper methods
        // SSS, PhilHealth, Pag-IBIG

        // 4. Calculate Taxable Income and Withholding Tax
        // Taxable Income = Gross - Total Gov Deductions

        // 5. Finalize Net Pay
        // slip.recalculateNetPay();

        // return slip; // Return the Payslip with all values set

        throw new UnsupportedOperationException("Not yet implemented");
    }

    // ============================
    // Optional Helper Methods
    // ============================
    // Implement these if you want better readability
    private BigDecimal calculateSSS(BigDecimal salary) {
        // Hint: Use TaxConstants.SSS_EMPLOYEE_RATE & SSS_MAX_CONTRIBUTION
        return BigDecimal.ZERO; // placeholder
    }

    private BigDecimal calculatePhilHealth(BigDecimal salary) {
        // Hint: Apply min/max contribution logic
        return BigDecimal.ZERO; // placeholder
    }

    private BigDecimal calculatePagIBIG(BigDecimal salary) {
        // Hint: Contribution capped at TaxConstants.PAGIBIG_MAX_CONTRIB
        return BigDecimal.ZERO; // placeholder
    }

    private BigDecimal calculateTax(BigDecimal taxableIncome) {
        // Hint: Implement TRAIN law tax brackets
        return BigDecimal.ZERO; // placeholder
    }
}
