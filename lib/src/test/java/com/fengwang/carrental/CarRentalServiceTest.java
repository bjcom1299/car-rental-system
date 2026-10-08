package com.fengwang.carrental;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

class CarRentalServiceTest {

    private static final LocalDateTime START =
            LocalDateTime.of(2026, 10, 10, 10, 0);

    @Test
    void rejectsEmptyFleet() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CarRentalService(
                        Collections.<Car>emptyList()));
    }

    @Test
    void rejectsNullCarInFleet() {
        assertThrows(
                NullPointerException.class,
                () -> new CarRentalService(
                        Arrays.asList(
                                new Car("SEDAN-1", CarType.SEDAN),
                                null)));
    }

    @Test
    void rejectsDuplicateCarIds() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CarRentalService(
                        Arrays.asList(
                                new Car("CAR-1", CarType.SEDAN),
                                new Car(" CAR-1 ", CarType.SUV))));
    }

    @Test
    void reservesCarOfRequestedType() {
        CarRentalService service = new CarRentalService(
                Arrays.asList(
                        new Car("SEDAN-1", CarType.SEDAN),
                        new Car("SUV-1", CarType.SUV)));

        Reservation reservation =
                service.reserve(CarType.SUV, START, 2);

        assertEquals(
                CarType.SUV,
                reservation.getCar().getType());
    }

    @Test
    void usesDifferentCarsForOverlappingReservations() {
        CarRentalService service = new CarRentalService(
                Arrays.asList(
                        new Car("SEDAN-1", CarType.SEDAN),
                        new Car("SEDAN-2", CarType.SEDAN)));

        Reservation first =
                service.reserve(CarType.SEDAN, START, 2);

        Reservation second =
                service.reserve(CarType.SEDAN, START, 2);

        assertNotEquals(
                first.getCar().getId(),
                second.getCar().getId());
    }

    @Test
    void throwsWhenOnlyCarHasOverlappingReservation() {
        CarRentalService service = new CarRentalService(
                Collections.singletonList(
                        new Car("SEDAN-1", CarType.SEDAN)));

        service.reserve(CarType.SEDAN, START, 2);

        assertThrows(
                NoCarAvailableException.class,
                () -> service.reserve(
                        CarType.SEDAN,
                        START.plusDays(1),
                        1));
    }

    @Test
    void allowsAdjacentReservationsOnSameCar() {
        CarRentalService service = new CarRentalService(
                Collections.singletonList(
                        new Car("SEDAN-1", CarType.SEDAN)));

        Reservation first =
                service.reserve(CarType.SEDAN, START, 2);

        Reservation second =
                service.reserve(
                        CarType.SEDAN,
                        START.plusDays(2),
                        1);

        assertSame(first.getCar(), second.getCar());
    }

    @Test
    void supportsAllRequiredCarTypes() {
        CarRentalService service = new CarRentalService(
                Arrays.asList(
                        new Car("SEDAN-1", CarType.SEDAN),
                        new Car("SUV-1", CarType.SUV),
                        new Car("VAN-1", CarType.VAN)));

        Reservation sedanReservation =
                service.reserve(CarType.SEDAN, START, 1);

        Reservation suvReservation =
                service.reserve(CarType.SUV, START, 1);

        Reservation vanReservation =
                service.reserve(CarType.VAN, START, 1);

        assertEquals(
                CarType.SEDAN,
                sedanReservation.getCar().getType());

        assertEquals(
                CarType.SUV,
                suvReservation.getCar().getType());

        assertEquals(
                CarType.VAN,
                vanReservation.getCar().getType());
    }

    @Test
    void throwsWhenAllCarsOfRequestedTypeAreReserved() {
        CarRentalService service = new CarRentalService(
                Arrays.asList(
                        new Car("SEDAN-1", CarType.SEDAN),
                        new Car("SEDAN-2", CarType.SEDAN)));

        service.reserve(CarType.SEDAN, START, 2);
        service.reserve(CarType.SEDAN, START, 2);

        assertThrows(
                NoCarAvailableException.class,
                () -> service.reserve(
                        CarType.SEDAN,
                        START,
                        2));
    }

    @Test
    void rejectsNullFleet() {
        assertThrows(
                NullPointerException.class,
                () -> new CarRentalService(null));
    }

    @Test
    void rejectsNullRequestedCarType() {
        CarRentalService service = new CarRentalService(
                Collections.singletonList(
                        new Car("SEDAN-1", CarType.SEDAN)));

        assertThrows(
                NullPointerException.class,
                () -> service.reserve(null, START, 1));
    }

    @Test
    void throwsWhenRequestedTypeIsNotInFleet() {
        CarRentalService service = new CarRentalService(
                Collections.singletonList(
                        new Car("SEDAN-1", CarType.SEDAN)));

        assertThrows(
                NoCarAvailableException.class,
                () -> service.reserve(
                        CarType.SUV,
                        START,
                        1));
    }
}