package com.motorph.oop.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Payroll and tax constants used throughout the system.
 * Centralizing these values avoids hardcoded magic numbers
 * and provides a single place to adjust rates and rules.
 */

public class TaxConstants {

    // Payroll constants
    public static final int WORK_DAYS_PER_MONTH = 26;
    public static final int HOURS_PER_DAY = 8;

    // SSS contribution rate (12%). Used as a base percentage in SSS calculation.
    public static final BigDecimal SSS_RATE = new BigDecimal("0.12");

    // SSS: Employee share 4.5% (capped)
    public static BigDecimal calculateSSS(BigDecimal monthlySalary) {
        BigDecimal sssRate = new BigDecimal("0.045");
        BigDecimal contribution = monthlySalary.multiply(sssRate).setScale(2, RoundingMode.HALF_UP);
        return contribution.min(new BigDecimal("1350")); // SSS cap
    }

    // PhilHealth: 2.5% shared (employee portion)
    public static BigDecimal calculatePhilHealth(BigDecimal monthlySalary) {
        BigDecimal phRate = new BigDecimal("0.025");
        BigDecimal contribution = monthlySalary.multiply(phRate).setScale(2, RoundingMode.HALF_UP);
        return contribution.min(new BigDecimal("2500")).max(new BigDecimal("250"));
    }

    // Pag-IBIG: 2% capped at ₱100
    public static BigDecimal calculatePagIBIG(BigDecimal monthlySalary) {
        BigDecimal pagibigRate = new BigDecimal("0.02");
        BigDecimal contribution = monthlySalary.multiply(pagibigRate).setScale(2, RoundingMode.HALF_UP);
        return contribution.min(new BigDecimal("100"));
    }

    // Simplified TRAIN Law Tax (0-30%)
    public static BigDecimal calculateTax(BigDecimal taxableIncome) {
        if (taxableIncome.compareTo(new BigDecimal("25000")) < 0)
            return BigDecimal.ZERO;
        BigDecimal tax = taxableIncome.multiply(new BigDecimal("0.15")).setScale(2, RoundingMode.HALF_UP);
        return tax.min(new BigDecimal("5000")); // Demo cap
    }
}
