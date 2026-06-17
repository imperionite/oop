package com.motorph.oop.tests;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.motorph.oop.service.DeductionCalculator;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeductionCalculatorTest {

    private DeductionCalculator calculator;

    @BeforeEach
    void setUp() {
        JSONObject config = new JSONObject();

        // SSS
        JSONArray sss = new JSONArray()
                .put(new JSONObject()
                        .put("salaryCap", 10000)
                        .put("contribution", 450))
                .put(new JSONObject()
                        .put("salaryCap", 20000)
                        .put("contribution", 900));

        // PhilHealth
        JSONArray philhealth = new JSONArray()
                .put(new JSONObject()
                        .put("minSalary", 0)
                        .put("maxSalary", 10000)
                        .put("fixedEmployeeContribution", 250))
                .put(new JSONObject()
                        .put("minSalary", 10001)
                        .put("maxSalary", 100000)
                        .put("fixedEmployeeContribution", JSONObject.NULL)
                        .put("rate", 0.05));

        // Pag-IBIG
        JSONArray pagibig = new JSONArray()
                .put(new JSONObject()
                        .put("salaryCap", 1500)
                        .put("contributionRate", 0.01))
                .put(new JSONObject()
                        .put("salaryCap", 100000)
                        .put("contributionRate", 0.02));

        // Tax
        JSONArray tax = new JSONArray()
                .put(new JSONObject()
                        .put("minTaxableIncome", 0)
                        .put("maxTaxableIncome", 20833)
                        .put("fixedTax", 0)
                        .put("excessOver", 0)
                        .put("percentageOver", 0))
                .put(new JSONObject()
                        .put("minTaxableIncome", 20833.01)
                        .put("maxTaxableIncome", 33333)
                        .put("fixedTax", 0)
                        .put("excessOver", 20833)
                        .put("percentageOver", 0.15));

        config.put("sss", sss);
        config.put("philhealth", philhealth);
        config.put("pagibig", pagibig);
        config.put("withholdingTax", tax);

        calculator = new DeductionCalculator(config);
    }

    @Test
    void shouldComputeSSSWithinFirstBracket() {
        BigDecimal result = calculator.computeSSS(new BigDecimal("8000"));

        assertEquals(
                new BigDecimal("450.0"),
                result
        );
    }

    @Test
    void shouldComputeSSSWithinSecondBracket() {
        BigDecimal result = calculator.computeSSS(new BigDecimal("15000"));

        assertEquals(
                new BigDecimal("900.0"),
                result
        );
    }

    @Test
    void shouldReturnMaximumSSSContributionWhenAboveAllBrackets() {
        BigDecimal result = calculator.computeSSS(new BigDecimal("50000"));

        assertEquals(
                new BigDecimal("1350.00"),
                result
        );
    }

    @Test
    void shouldComputePhilHealthUsingFixedContribution() {
        BigDecimal result = calculator.computePhilHealth(
                new BigDecimal("8000"));

        assertEquals(
                new BigDecimal("250.0"),
                result
        );
    }

    @Test
    void shouldComputePhilHealthUsingPercentageRate() {
        BigDecimal result = calculator.computePhilHealth(
                new BigDecimal("20000"));

        // 20,000 × 5% ÷ 2 = 500.00
        assertEquals(
                new BigDecimal("500.00"),
                result
        );
    }

    @Test
    void shouldReturnZeroPhilHealthWhenNoBracketMatches() {
        BigDecimal result = calculator.computePhilHealth(
                new BigDecimal("999999"));

        assertEquals(
                BigDecimal.ZERO,
                result
        );
    }

    @Test
    void shouldComputePagIbigUsingOnePercentRate() {
        BigDecimal result = calculator.computePagIbig(
                new BigDecimal("1000"));

        assertEquals(
                new BigDecimal("10.00"),
                result
        );
    }

    @Test
    void shouldComputePagIbigUsingTwoPercentRate() {
        BigDecimal result = calculator.computePagIbig(
                new BigDecimal("10000"));

        assertEquals(
                new BigDecimal("200.00"),
                result
        );
    }

    @Test
    void shouldCapPagIbigContributionAt200() {
        BigDecimal result = calculator.computePagIbig(
                new BigDecimal("50000"));

        assertEquals(
                new BigDecimal("200.00"),
                result
        );
    }

    @Test
    void shouldComputeTaxForNonTaxableBracket() {
        BigDecimal result = calculator.computeTax(
                new BigDecimal("15000"));

        assertEquals(
                new BigDecimal("0.00"),
                result
        );
    }

    @Test
    void shouldComputeTaxForTaxableBracket() {
        BigDecimal result = calculator.computeTax(
                new BigDecimal("30000"));

        // (30000 - 20833) * 15%
        assertEquals(
                new BigDecimal("1375.05"),
                result
        );
    }

    @Test
    void shouldReturnZeroWhenNoTaxBracketMatches() {
        BigDecimal result = calculator.computeTax(
                new BigDecimal("999999"));

        assertEquals(
                BigDecimal.ZERO,
                result
        );
    }
}