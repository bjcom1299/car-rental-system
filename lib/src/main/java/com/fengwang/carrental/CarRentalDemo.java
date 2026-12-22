package com.fengwang.carrental;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public final class CarRentalDemo {

    public static void main(String[] args) {
        List<Car> fleet = Arrays.asList(
                new Car("SEDAN-1", CarType.SEDAN),
                new Car("SEDAN-2", CarType.SEDAN),
                new Car("SUV-1", CarType.SUV),
                new Car("VAN-1", CarType.VAN));

        ReservationService service =
                new CarRentalService(fleet);

        LocalDateTime start =
                LocalDateTime.of(2026, 10, 10, 10, 0);

        try {
            Reservation reservation =
                    service.reserve(CarType.SEDAN, start, 2);

            System.out.println("Reservation confirmed");
            System.out.println(
                    "Car ID: " + reservation.getCar().getId());
            System.out.println(
                    "Car type: " + reservation.getCar().getType());
            System.out.println(
                    "Start: "
                            + reservation.getRentalPeriod().getStart());
            System.out.println(
                    "End: "
                            + reservation.getRentalPeriod().getEnd());

        } catch (NoCarAvailableException exception) {
            System.out.println(
                    "Reservation failed: "
                            + exception.getMessage());
        }
    }
}