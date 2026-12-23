package com.fengwang.carrental.web.dto;

import javax.validation.constraints.NotNull;

public class ReservationOperationRequest {

    @NotNull
    private ReservationOperation operation;

    public ReservationOperation getOperation() {
        return operation;
    }

    public void setOperation(ReservationOperation operation) {
        this.operation = operation;
    }
}
