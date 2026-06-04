package com.neobank.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LoanAccountResponse(
        Long id,
        Long loanApplicationId,
        BigDecimal principalAmount,
        BigDecimal annualInterestRate,
        Integer tenureMonths,
        BigDecimal emiAmount,
        LocalDate startDate,
        LocalDateTime createdAt
) {
}
