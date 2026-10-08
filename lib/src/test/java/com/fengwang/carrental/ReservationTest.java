package com.fengwang.carrental;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class ReservationTest {

    @Test
    void rejectsNullCar() {
        RentalPeriod period = new RentalPeriod(
                LocalDateTime.of(2026, 10, 10, 10, 0), 1);

        assertThrows(
                NullPointerException.class,
                () -> new Reservation(null, period));
    }

    @Test
    void rejectsNullRentalPeriod() {
        Car car = new Car("SEDAN-1", CarType.SEDAN);

        assertThrows(
                NullPointerException.class,
                () -> new Reservation(car, null));
    }

    @Test
    void storesCarAndRentalPeriod() {
        Car car = new Car("SEDAN-1", CarType.SEDAN);
        RentalPeriod period = new RentalPeriod(
                LocalDateTime.of(2026, 10, 10, 10, 0), 1);

        Reservation reservation = new Reservation(car, period);

        assertSame(car, reservation.getCar());
        assertSame(period, reservation.getRentalPeriod());
    }
}