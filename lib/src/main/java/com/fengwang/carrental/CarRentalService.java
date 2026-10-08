package com.fengwang.carrental;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class CarRentalService {
    private final List<Car> cars;
    private final List<Reservation> reservations;

    public CarRentalService(List<Car> cars) {
        Objects.requireNonNull(cars, "Fleet must not be null");

        if (cars.isEmpty()) {
            throw new IllegalArgumentException(
                    "Fleet must contain at least one car");
        }

        Set<String> carIds = new HashSet<String>();
        List<Car> fleetCopy = new ArrayList<Car>();

        for (Car car : cars) {
            Objects.requireNonNull(
                    car, "Fleet must not contain a null car");

            if (!carIds.add(car.getId())) {
                throw new IllegalArgumentException(
                        "Duplicate car id: " + car.getId());
            }

            fleetCopy.add(car);
        }

        this.cars = Collections.unmodifiableList(fleetCopy);
        this.reservations = new ArrayList<Reservation>();
    }

    public synchronized Reservation reserve(
            CarType carType,
            LocalDateTime start,
            int numberOfDays) {

        Objects.requireNonNull(
                carType, "Car type must not be null");

        RentalPeriod requestedPeriod =
                new RentalPeriod(start, numberOfDays);

        for (Car car : cars) {
            if (car.getType() == carType
                    && isAvailable(car, requestedPeriod)) {

                Reservation reservation =
                        new Reservation(car, requestedPeriod);

                reservations.add(reservation);
                return reservation;
            }
        }

        throw new NoCarAvailableException(carType);
    }

    private boolean isAvailable(
            Car car,
            RentalPeriod requestedPeriod) {

        for (Reservation reservation : reservations) {
            boolean sameCar = reservation.getCar()
                    .getId()
                    .equals(car.getId());

            if (sameCar
                    && reservation.overlaps(requestedPeriod)) {
                return false;
            }
        }

        return true;
    }
}