package com.neobank.dto;

import com.neobank.entity.LoanRepaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanRepaymentResponse(
        Long id,
        Integer installmentNumber,
        LocalDate dueDate,
        BigDecimal emiAmount,
        BigDecimal principalComponent,
        BigDecimal interestComponent,
        LoanRepaymentStatus paymentStatus
) {
}
