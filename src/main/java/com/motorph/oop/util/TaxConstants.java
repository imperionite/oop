package com.motorph.oop.util;

import java.math.BigDecimal;

/**
 * ⚖ Centralized repository for all government deductions and tax brackets.
 * 
 * Purpose:
 * - Provides a single source of truth for payroll calculations.
 * - Prevents hardcoding numbers in multiple places.
 * - Makes future updates easier (change rate once, applies everywhere).
 *
 * How Team Members Should Use This:
 * - PayrollServiceImpl uses these constants for calculations.
 * - Views and DAO should never reference TaxConstants.
 * - Always apply BigDecimal for monetary precision, do NOT use double.
 *
 * Key Notes:
 * - All rates are expressed as decimals (e.g., 0.045 = 4.5%)
 * - SSS_MAX_MSC = Maximum Salary Credit (used to cap contributions)
 * - PHILHEALTH_MIN/MAX_CONTRIB = Floor & ceiling for PhilHealth deductions
 * - PAGIBIG_MAX_CONTRIB = Maximum deduction cap for Pag-IBIG
 * - TAX_THRESHOLD_* = TRAIN Law monthly income thresholds for progressive tax
 */
public class TaxConstants {

    // -------------------------------
    // SSS (Social Security System)
    // -------------------------------
    public static final BigDecimal SSS_EMPLOYEE_RATE = new BigDecimal("0.045");
    public static final BigDecimal SSS_MAX_CONTRIBUTION = new BigDecimal("1350.00");
    public static final BigDecimal SSS_MAX_MSC = new BigDecimal("29750.00");

    // -------------------------------
    // PhilHealth 
    // -------------------------------
    public static final BigDecimal PHILHEALTH_EMPLOYEE_RATE = new BigDecimal("0.025");
    public static final BigDecimal PHILHEALTH_MIN_CONTRIB = new BigDecimal("250.00");
    public static final BigDecimal PHILHEALTH_MAX_CONTRIB = new BigDecimal("2500.00");

    // -------------------------------
    // Pag-IBIG
    // -------------------------------
    public static final BigDecimal PAGIBIG_RATE = new BigDecimal("0.02");
    public static final BigDecimal PAGIBIG_MAX_CONTRIB = new BigDecimal("200.00");

    // -------------------------------
    // TRAIN Law Tax Brackets (Monthly)
    // -------------------------------
    public static final BigDecimal TAX_THRESHOLD_1 = new BigDecimal("20833.00");
    public static final BigDecimal TAX_THRESHOLD_2 = new BigDecimal("33333.00");
    public static final BigDecimal TAX_BASE_2 = new BigDecimal("1875.00");
}
