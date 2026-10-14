package com.fengwang.carrental;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class CarRentalService {
    private final List<Car> cars;
    private final Map<String, List<Reservation>> reservationsByCarId = 
        new HashMap<>();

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
            // using car id as key to map to a list of reservations for that car
            // car id is a String, we do not need to write equals() and hashCode() for String, as it is already implemented in the String class
            reservationsByCarId.put(car.getId(), new ArrayList<Reservation>());
        }

        this.cars = Collections.unmodifiableList(fleetCopy);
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

                reservationsByCarId.get(car.getId()).add(reservation);
                return reservation;
            }
        }

        throw new NoCarAvailableException(carType);
    }

    private boolean isAvailable(
            Car car,
            RentalPeriod requestedPeriod) {

        for (Reservation reservation : reservationsByCarId.get(car.getId())) {
            if (reservation.overlaps(requestedPeriod)) {
                return false;
            }
        }

        return true;
    }
}