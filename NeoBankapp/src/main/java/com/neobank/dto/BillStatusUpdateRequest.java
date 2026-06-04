package com.neobank.dto;

import com.neobank.entity.BillStatus;
import jakarta.validation.constraints.NotNull;

public class BillStatusUpdateRequest {

    @NotNull
    private BillStatus status;

    public BillStatusUpdateRequest() {}

    public BillStatus getStatus() {
        return status;
    }

    public void setStatus(BillStatus status) {
        this.status = status;
    }
}