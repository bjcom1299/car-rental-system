package com.fengwang.carrental;

import java.util.Objects;
import java.util.UUID;

public final class Reservation {
    private final UUID id;
    private final Car car;
    private final RentalPeriod rentalPeriod;
    private final ReservationStatus status;

    public Reservation(Car car, RentalPeriod rentalPeriod) {
    this(
        UUID.randomUUID(),
        car,
        rentalPeriod,
        ReservationStatus.CONFIRMED
    );
}

    private Reservation(
            UUID id,
            Car car,
            RentalPeriod rentalPeriod,
            ReservationStatus status) {

        this.id = Objects.requireNonNull(id);
        this.car = Objects.requireNonNull(car);
        this.rentalPeriod = Objects.requireNonNull(rentalPeriod);
        this.status = Objects.requireNonNull(status);
    }


    public Car getCar() {
        return car;
    }

    public UUID getId() {
    return id;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public RentalPeriod getRentalPeriod() {
        return rentalPeriod;
    }

    public boolean overlaps(RentalPeriod otherPeriod) {
        return rentalPeriod.overlaps(otherPeriod);
    }

    public Reservation cancel() {
        if (status == ReservationStatus.CANCELLED) {
            return this;
        }

        return new Reservation(
            id,
            car,
            rentalPeriod,
            ReservationStatus.CANCELLED
        );
    }
}