package com.neobank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record LoanApplicationRequest(
        @NotNull(message = "Loan product id is required")
        Long loanProductId,

        @NotNull(message = "Requested amount is required")
        @DecimalMin(value = "0.01", message = "Requested amount must be greater than zero")
        BigDecimal requestedAmount,

        @NotNull(message = "Requested tenure is required")
        Integer requestedTenureMonths
) {
}
