package com.motorph.oop.util;

import java.math.BigDecimal;

/**
 * ⚖ Centralized repository for all government deductions and tax brackets.
 * * Purpose:
 * - Provides a single source of truth for payroll calculations.
 * - Prevents hardcoding numbers in multiple places.
 * - Makes future updates easier (change rate once, applies everywhere).
 *
 * How Team Members Should Use This:
 * - PayrollServiceImpl uses these constants for calculations.
 * - Always apply BigDecimal for monetary precision, do NOT use double.
 *
 * Key Notes:
 * - SSS_MAX_MSC: Used to cap contributions at ₱1,350.00.
 * - TAX_THRESHOLD: Monthly income thresholds for progressive tax.
 */
public class TaxConstants {

    // ---------------------------------------------------------
    // SSS (Social Security System) - 2024 Rates
    // ---------------------------------------------------------
    public static final BigDecimal SSS_EMPLOYEE_RATE = new BigDecimal("0.045");
    public static final BigDecimal SSS_MAX_CONTRIBUTION = new BigDecimal("1350.00");
    public static final BigDecimal SSS_MAX_MSC = new BigDecimal("29750.00");

    // ---------------------------------------------------------
    // PhilHealth - 5% total (2.5% Employee Share)
    // ---------------------------------------------------------
    public static final BigDecimal PHILHEALTH_EMPLOYEE_RATE = new BigDecimal("0.025");
    public static final BigDecimal PHILHEALTH_MIN_CONTRIB = new BigDecimal("250.00");
    public static final BigDecimal PHILHEALTH_MAX_CONTRIB = new BigDecimal("2500.00");

    // ---------------------------------------------------------
    // Pag-IBIG - 2% capped at ₱200
    // ---------------------------------------------------------
    public static final BigDecimal PAGIBIG_RATE = new BigDecimal("0.02");
    public static final BigDecimal PAGIBIG_MAX_CONTRIB = new BigDecimal("200.00");

    // ---------------------------------------------------------
    // TRAIN Law Tax Brackets (Monthly Taxable Income)
    // ---------------------------------------------------------

    // Bracket 1: 0 - 20,833 (0%)
    public static final BigDecimal TAX_THRESHOLD_1 = new BigDecimal("20833.00");

    // Bracket 2: 20,833 - 33,332 (15% of excess over 20,833)
    public static final BigDecimal TAX_THRESHOLD_2 = new BigDecimal("33333.00");
    public static final BigDecimal TAX_RATE_2 = new BigDecimal("0.15");

    // Bracket 3: 33,333 - 66,666 (1,875 + 20% of excess over 33,333)
    public static final BigDecimal TAX_THRESHOLD_3 = new BigDecimal("66667.00");
    public static final BigDecimal TAX_BASE_3 = new BigDecimal("1875.00");
    public static final BigDecimal TAX_RATE_3 = new BigDecimal("0.20");

    // Bracket 4: 66,667 - 166,666 (8,541.67 + 25% of excess over 66,667)
    public static final BigDecimal TAX_THRESHOLD_4 = new BigDecimal("166667.00");
    public static final BigDecimal TAX_BASE_4 = new BigDecimal("8541.67");
    public static final BigDecimal TAX_RATE_4 = new BigDecimal("0.25");
}