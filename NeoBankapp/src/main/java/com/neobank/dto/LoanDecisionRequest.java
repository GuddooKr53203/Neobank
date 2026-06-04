package com.neobank.dto;

import com.neobank.entity.LoanDecision;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoanDecisionRequest(
        @NotNull(message = "Decision is required")
        LoanDecision decision,

        @Size(max = 500, message = "Admin remarks must be at most 500 characters")
        String adminRemarks
) {
}
