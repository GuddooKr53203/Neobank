package com.neobank.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public final class LoanEmiCalculator {

    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);

    private LoanEmiCalculator() {
    }

    public static BigDecimal calculateMonthlyEmi(BigDecimal principal,
                                                 BigDecimal annualInterestRate,
                                                 int tenureMonths) {
        if (principal == null || annualInterestRate == null || tenureMonths <= 0) {
            throw new IllegalArgumentException("Invalid EMI calculation inputs");
        }

        if (annualInterestRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(tenureMonths), 2, RoundingMode.HALF_UP);
        }

        BigDecimal monthlyRate = annualInterestRate
                .divide(BigDecimal.valueOf(12), 12, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(100), 12, RoundingMode.HALF_UP);

        BigDecimal onePlusRPowerN = BigDecimal.ONE.add(monthlyRate).pow(tenureMonths, MC);
        BigDecimal numerator = principal.multiply(monthlyRate, MC).multiply(onePlusRPowerN, MC);
        BigDecimal denominator = onePlusRPowerN.subtract(BigDecimal.ONE, MC);

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal monthlyRate(BigDecimal annualInterestRate) {
        return annualInterestRate
                .divide(BigDecimal.valueOf(12), 12, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(100), 12, RoundingMode.HALF_UP);
    }
}
