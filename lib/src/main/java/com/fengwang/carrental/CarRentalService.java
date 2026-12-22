package com.fengwang.carrental;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.UUID;
import java.util.Optional;

public final class CarRentalService implements ReservationService {
    private final List<Car> cars;
    private final ConcurrentHashMap<String, List<Reservation>> reservationsByCarId = 
        new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Reservation>
        reservationsById = new ConcurrentHashMap<>();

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

    @Override 
    public Reservation reserve(
            CarType carType,
            LocalDateTime start,
            int numberOfDays) {

        Objects.requireNonNull(
                carType, "Car type must not be null");

        RentalPeriod requestedPeriod =
                new RentalPeriod(start, numberOfDays);

        for (Car car : cars) {
            if (car.getType() == carType)
            {
                AtomicReference<Reservation> result =
                    new AtomicReference<>();
                reservationsByCarId.compute(
                    car.getId(),
                    (carId, reservations) -> {
                        for (Reservation reservation : reservations) {
                            if (reservation.overlaps(requestedPeriod)) {
                                return reservations; // not available
                            }
                        }

                        Reservation newReservation = new Reservation(car, requestedPeriod); 
                        reservations.add(newReservation);

                        // Update the secondary index
                        reservationsById.put(
                            newReservation.getId(),
                            newReservation);

                        result.set(newReservation);
                        return reservations;
                    });

                Reservation reservation = result.get();
                if (reservation != null) {
                return reservation;
                }
            }
        }
        throw new NoCarAvailableException(carType);
    }

    @Override
    public Optional<Reservation> findReservationById(UUID id) {

        Objects.requireNonNull(
            id, "Reservation ID must not be null"
        );

        return Optional.ofNullable(reservationsById.get(id));
    }

    @Override
    public CancellationResult cancelReservation(UUID id) {

        Objects.requireNonNull(id, "Reservation ID must not be null");

        Reservation existing = reservationsById.get(id);

        if (existing == null) {
            return CancellationResult.NOT_FOUND;
        }

        String carId = existing.getCar().getId();

        AtomicReference<CancellationResult> result = new AtomicReference<>(CancellationResult.NOT_FOUND);

        reservationsByCarId.compute(carId, (key, reservations) -> {

            // Retrieve the latest reservation state
            Reservation current = reservationsById.get(id);

            if (current.getStatus() == ReservationStatus.CANCELLED) {
                result.set(CancellationResult.ALREADY_CANCELLED);
                return reservations;
            }

            Reservation cancelled = current.cancel();

            // Remove the active reservation from the car-based index
            if (!reservations.remove(current)) {
                throw new IllegalStateException(
                    "Active reservation not found: " + id
                );
            }

            // Preserve the cancelled reservation in the UUID-based index
            reservationsById.put(id, cancelled);

            result.set(CancellationResult.CANCELLED);

            return reservations;
        });

        return result.get();
    }
}
