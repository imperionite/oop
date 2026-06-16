package com.motorph.oop.tests;

import com.motorph.oop.model.Employee;
import com.motorph.oop.service.BenefitCalculator;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class BenefitCalculatorTest {

    @Test
    void calculatesTotalBenefitsCorrectly() {
        Employee mockEmployee = Mockito.mock(Employee.class);

        when(mockEmployee.getRiceSubsidy()).thenReturn(new BigDecimal("1500.00"));
        when(mockEmployee.getPhoneAllowance()).thenReturn(new BigDecimal("1000.00"));
        when(mockEmployee.getClothingAllowance()).thenReturn(new BigDecimal("500.00"));

        BigDecimal result = BenefitCalculator.calculateTotalBenefits(mockEmployee);

        assertEquals(new BigDecimal("3000.00"), result);
    }

    @Test
    void returnsZeroWhenAllBenefitsAreZero() {
        Employee mockEmployee = Mockito.mock(Employee.class);

        when(mockEmployee.getRiceSubsidy()).thenReturn(BigDecimal.ZERO);
        when(mockEmployee.getPhoneAllowance()).thenReturn(BigDecimal.ZERO);
        when(mockEmployee.getClothingAllowance()).thenReturn(BigDecimal.ZERO);

        BigDecimal result = BenefitCalculator.calculateTotalBenefits(mockEmployee);

        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void handlesLargeBenefitValues() {
        Employee mockEmployee = Mockito.mock(Employee.class);

        when(mockEmployee.getRiceSubsidy()).thenReturn(new BigDecimal("10000.00"));
        when(mockEmployee.getPhoneAllowance()).thenReturn(new BigDecimal("5000.00"));
        when(mockEmployee.getClothingAllowance()).thenReturn(new BigDecimal("3000.00"));

        BigDecimal result = BenefitCalculator.calculateTotalBenefits(mockEmployee);

        assertEquals(new BigDecimal("18000.00"), result);
    }
}
