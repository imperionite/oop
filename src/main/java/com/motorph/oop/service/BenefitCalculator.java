package com.motorph.oop.service;

import com.motorph.oop.model.Employee;

import java.math.BigDecimal;

public class BenefitCalculator {
    public static BigDecimal calculateTotalBenefits(Employee employee) {
        return employee.getRiceSubsidy()
                .add(employee.getPhoneAllowance())
                .add(employee.getClothingAllowance());
    }
}
