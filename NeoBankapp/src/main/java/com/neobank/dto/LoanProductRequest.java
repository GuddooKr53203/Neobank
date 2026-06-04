package com.neobank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record LoanProductRequest(
        @NotBlank(message = "Product name is required")
        @Size(max = 100, message = "Product name must be at most 100 characters")
        String productName,

        @NotNull(message = "Minimum amount is required")
        @DecimalMin(value = "0.01", message = "Minimum amount must be greater than zero")
        BigDecimal minAmount,

        @NotNull(message = "Maximum amount is required")
        @DecimalMin(value = "0.01", message = "Maximum amount must be greater than zero")
        BigDecimal maxAmount,

        @NotNull(message = "Annual interest rate is required")
        @DecimalMin(value = "0.01", message = "Annual interest rate must be greater than zero")
        BigDecimal annualInterestRate,

        @NotEmpty(message = "Allowed tenures are required")
        List<Integer> allowedTenures
) {
}
