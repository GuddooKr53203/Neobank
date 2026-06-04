package com.neobank.dto;

import com.neobank.entity.LoanApplicationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanApplicationResponse(
        Long id,
        Long userId,
        Long loanProductId,
        String loanProductName,
        BigDecimal requestedAmount,
        Integer requestedTenureMonths,
        LoanApplicationStatus status,
        String adminRemarks,
        LocalDateTime createdAt,
        LocalDateTime decidedAt,
        Long loanAccountId
) {
}
