package com.fengwang.carrental;

import java.util.Objects;
import java.util.UUID;

public final class Reservation {
    private final UUID id;
    private final Car car;
    private final RentalPeriod rentalPeriod;

    public Reservation(Car car, RentalPeriod rentalPeriod) {
        this.car = Objects.requireNonNull(
                car, "Car must not be null");

        this.rentalPeriod = Objects.requireNonNull(
                rentalPeriod, "Rental period must not be null");
        this.id = UUID.randomUUID();
    }

    public Car getCar() {
        return car;
    }

    public UUID getId() {
    return id;
    }

    public RentalPeriod getRentalPeriod() {
        return rentalPeriod;
    }

    public boolean overlaps(RentalPeriod otherPeriod) {
        return rentalPeriod.overlaps(otherPeriod);
    }
}