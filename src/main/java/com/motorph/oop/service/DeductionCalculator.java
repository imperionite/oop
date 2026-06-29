package com.motorph.oop.service;

import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DeductionCalculator {
    private final JSONObject config;

    public DeductionCalculator(JSONObject config) {
        this.config = config;
    }

    public BigDecimal computeSSS(BigDecimal salary) {
        JSONArray sssTable = config.optJSONArray("sss");
        if (sssTable == null) {
            return BigDecimal.ZERO;
        }
        double sal = salary.doubleValue();
        for (int i = 0; i < sssTable.length(); i++) {
            JSONObject bracket = sssTable.getJSONObject(i);
            if (sal <= bracket.getDouble("salaryCap")) {
                return BigDecimal.valueOf(bracket.getDouble("contribution"));
            }
        }
        return new BigDecimal("1350.00");
    }

    public BigDecimal computePhilHealth(BigDecimal salary) {
        JSONArray phTable = config.optJSONArray("philhealth");
        if (phTable == null) {
            return BigDecimal.ZERO;
        }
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

    public BigDecimal computePagIbig(BigDecimal salary) {
        JSONArray pagibigTable = config.optJSONArray("pagibig");
        if (pagibigTable == null) {
            return BigDecimal.ZERO;
        }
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

    public BigDecimal computeTax(BigDecimal taxable) {
        JSONArray taxTable = config.optJSONArray("withholdingTax");
        if (taxTable == null) {
            return BigDecimal.ZERO;
        }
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
