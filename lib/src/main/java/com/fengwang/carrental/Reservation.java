package com.fengwang.carrental;

import java.util.Objects;

public final class Reservation {
    private final Car car;
    private final RentalPeriod rentalPeriod;

    public Reservation(Car car, RentalPeriod rentalPeriod) {
        this.car = Objects.requireNonNull(
                car, "Car must not be null");

        this.rentalPeriod = Objects.requireNonNull(
                rentalPeriod, "Rental period must not be null");
    }

    public Car getCar() {
        return car;
    }

    public RentalPeriod getRentalPeriod() {
        return rentalPeriod;
    }

    public boolean overlaps(RentalPeriod otherPeriod) {
        return rentalPeriod.overlaps(otherPeriod);
    }
}