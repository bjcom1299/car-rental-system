package com.fengwang.carrental.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fengwang.carrental.CarType;
import com.fengwang.carrental.ReservationStatus;

public final class ReservationResponse {

    private final UUID id;
    private final String carId;
    private final CarType carType;
    private final LocalDateTime startDateTime;
    private final LocalDateTime endDateTime;
    private final ReservationStatus status;

    public ReservationResponse(
            UUID id,
            String carId,
            CarType carType,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            ReservationStatus status) {

        this.id = id;
        this.carId = carId;
        this.carType = carType;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getCarId() {
        return carId;
    }

    public CarType getCarType() {
        return carType;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}
