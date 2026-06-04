package com.neobank.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoanEmiCalculatorTest {

    @Test
    void shouldCalculateKnownEmiValue() {
        BigDecimal principal = new BigDecimal("100000.00");
        BigDecimal annualRate = new BigDecimal("12.00");
        int tenure = 12;

        BigDecimal emi = LoanEmiCalculator.calculateMonthlyEmi(principal, annualRate, tenure);

        assertEquals(new BigDecimal("8884.88"), emi);
    }

    @Test
    void shouldHandleZeroInterestAsFlatPrincipalDivision() {
        BigDecimal emi = LoanEmiCalculator.calculateMonthlyEmi(
                new BigDecimal("120000.00"),
                BigDecimal.ZERO,
                12
        );

        assertEquals(new BigDecimal("10000.00"), emi);
    }

    @Test
    void totalPrincipalRecoveredWithRoundingTolerance() {
        BigDecimal principal = new BigDecimal("250000.00");
        BigDecimal annualRate = new BigDecimal("10.5");
        int tenure = 36;

        BigDecimal emi = LoanEmiCalculator.calculateMonthlyEmi(principal, annualRate, tenure);
        BigDecimal monthlyRate = LoanEmiCalculator.monthlyRate(annualRate);

        BigDecimal balance = principal;
        BigDecimal principalRecovered = BigDecimal.ZERO;

        for (int i = 1; i <= tenure; i++) {
            BigDecimal interest = balance.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principalComponent = emi.subtract(interest).setScale(2, RoundingMode.HALF_UP);

            if (i == tenure || principalComponent.compareTo(balance) > 0) {
                principalComponent = balance;
            }

            principalRecovered = principalRecovered.add(principalComponent);
            balance = balance.subtract(principalComponent).setScale(2, RoundingMode.HALF_UP);
        }

        assertEquals(principal.setScale(2, RoundingMode.HALF_UP), principalRecovered.setScale(2, RoundingMode.HALF_UP));
        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), balance.setScale(2, RoundingMode.HALF_UP));
    }
}
