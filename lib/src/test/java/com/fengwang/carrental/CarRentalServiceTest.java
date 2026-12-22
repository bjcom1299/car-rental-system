package com.fengwang.carrental;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;


import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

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
        ReservationService service = new CarRentalService(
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
        ReservationService service = new CarRentalService(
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
        ReservationService service = new CarRentalService(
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
        ReservationService service = new CarRentalService(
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
        ReservationService service = new CarRentalService(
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
        ReservationService service = new CarRentalService(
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
        ReservationService service = new CarRentalService(
                Collections.singletonList(
                        new Car("SEDAN-1", CarType.SEDAN)));

        assertThrows(
                NullPointerException.class,
                () -> service.reserve(null, START, 1));
    }

    @Test
    void throwsWhenRequestedTypeIsNotInFleet() {
        ReservationService service = new CarRentalService(
                Collections.singletonList(
                        new Car("SEDAN-1", CarType.SEDAN)));

        assertThrows(
                NoCarAvailableException.class,
                () -> service.reserve(
                        CarType.SUV,
                        START,
                        1));
    }

    @Test
    void multipleThreadsShouldNotDoubleBookSameCar()
        throws Exception {

        Car car = new Car("CAR-001", CarType.SEDAN);

        ReservationService service =
                new CarRentalService(Collections.singletonList(car));

        int numberOfThreads = 10;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfThreads);

        CountDownLatch readyLatch =
                new CountDownLatch(numberOfThreads);

        CountDownLatch startLatch = new CountDownLatch(1);

        List<Future<Boolean>> futures = new ArrayList<>();

        try {
                for (int i = 0; i < numberOfThreads; i++) {

                Future<Boolean> future = executor.submit(() -> {

                        readyLatch.countDown();
                        startLatch.await();

                        try {
                        Reservation reservation =
                                service.reserve(CarType.SEDAN, START, 1);

                        assertSame(
                                reservation,
                                service.findReservationById(
                                reservation.getId()
                                ).get()
                        );

                        return true;

                        } catch (NoCarAvailableException e) {
                        return false;
                        }
                });

                futures.add(future);
                }

                assertTrue(readyLatch.await(5, TimeUnit.SECONDS));

                startLatch.countDown();

                int successes = 0;
                int failures = 0;

                for (Future<Boolean> future : futures) {
                if (future.get(5, TimeUnit.SECONDS)) {
                        successes++;
                } else {
                        failures++;
                }
                }

                assertEquals(1, successes);
                assertEquals(numberOfThreads - 1, failures);

        } finally {
                executor.shutdownNow();
        }
    }
    @Test
    void findsReservationById() {

        ReservationService service = new CarRentalService(
                Collections.singletonList(
                new Car("SEDAN-1", CarType.SEDAN)
                )
        );

        Reservation reservation =
                service.reserve(CarType.SEDAN, START, 2);

        assertSame(
                reservation,
                service.findReservationById(
                reservation.getId()
                ).get()
        );
    }
    @Test
    void returnsEmptyForUnknownReservationId() {

        ReservationService service = new CarRentalService(
                Collections.singletonList(
                new Car("SEDAN-1", CarType.SEDAN)
                )
        );

        assertFalse(
                service.findReservationById(
                UUID.randomUUID()
                ).isPresent()
        );
    }
    @Test
    void rejectsNullReservationId() {

        ReservationService service = new CarRentalService(
                Collections.singletonList(
                new Car("SEDAN-1", CarType.SEDAN)
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> service.findReservationById(null)
        );
    }
    @Test
    void cancelsConfirmedReservation() {
        ReservationService service = new CarRentalService(
                Collections.singletonList(
                new Car("SEDAN-1", CarType.SEDAN)
                )
        );

        Reservation reservation =
                service.reserve(CarType.SEDAN, START, 2);

        assertEquals(
            CancellationResult.CANCELLED,
            service.cancelReservation(reservation.getId())
        );

        assertEquals(
                ReservationStatus.CANCELLED,
                service.findReservationById(
                reservation.getId()
                ).get().getStatus()
        );
    }
    @Test
    void allowsRebookingAfterCancellation() {
        ReservationService service = new CarRentalService(
                Collections.singletonList(
                new Car("SEDAN-1", CarType.SEDAN)
                )
        );

        Reservation first =
                service.reserve(CarType.SEDAN, START, 2);

        assertEquals(
            CancellationResult.CANCELLED,
            service.cancelReservation(first.getId())
  );

        Reservation second =
                service.reserve(CarType.SEDAN, START, 2);

        assertSame(first.getCar(), second.getCar());
        assertNotEquals(first.getId(), second.getId());
    }
    @Test
    void rejectsRepeatedCancellation() {
        ReservationService service = new CarRentalService(
                Collections.singletonList(
                new Car("SEDAN-1", CarType.SEDAN)
                )
        );

        Reservation reservation =
                service.reserve(CarType.SEDAN, START, 2);

        assertEquals(
            CancellationResult.CANCELLED,
            service.cancelReservation(reservation.getId())
  );

        assertEquals(
            CancellationResult.ALREADY_CANCELLED,
            service.cancelReservation(reservation.getId())
        );
    }
    @Test
    void rejectsCancellationOfUnknownReservation() {
        ReservationService service = new CarRentalService(
                Collections.singletonList(
                new Car("SEDAN-1", CarType.SEDAN)
                )
        );

        assertEquals(
            CancellationResult.NOT_FOUND,
            service.cancelReservation(UUID.randomUUID())
 );
    }
    @Test
    void rejectsNullCancellationId() {
        ReservationService service = new CarRentalService(
                Collections.singletonList(
                new Car("SEDAN-1", CarType.SEDAN)
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> service.cancelReservation(null)
        );
    }

    @Test
    void multipleThreadsShouldCancelReservationOnlyOnce()
        throws Exception {

        ReservationService service = new CarRentalService(
                Collections.singletonList(
                new Car("SEDAN-1", CarType.SEDAN)
                )
        );

        /* System.out.printf(
                "[Test] Thread name: %s, ID: %d%n",
                Thread.currentThread().getName(),
                Thread.currentThread().getId()
        ); */

        Reservation reservation =
                service.reserve(CarType.SEDAN, START, 2);

        int numberOfThreads = 10;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfThreads);

        CountDownLatch readyLatch =
                new CountDownLatch(numberOfThreads);

        CountDownLatch startLatch = new CountDownLatch(1);

        List<Future<CancellationResult>> futures = new ArrayList<>();

        try {
                for (int i = 0; i < numberOfThreads; i++) {

                Future<CancellationResult> future = executor.submit(() -> {

                        // String threadName = Thread.currentThread().getName();

                        // System.out.printf("[%s] Ready%n", threadName);

                        readyLatch.countDown();
                        startLatch.await();

                        /* System.out.printf(
                        "[%s] Started execution%n",
                        Thread.currentThread().getName()
                        ); */

                        // System.out.printf("[%s] Cancelling reservation%n", threadName);

                        CancellationResult result = service.cancelReservation(reservation.getId());

                        /*  System.out.printf(
                                "[%s] Cancellation result: %b%n",
                                threadName,
                                result
                        ); */
                        return result;
                });

                futures.add(future);
                }

                assertTrue(readyLatch.await(5, TimeUnit.SECONDS));

                /* System.out.printf(
                        "[%s] Releasing workers, ready count: %d%n",
                        Thread.currentThread().getName(),
                        readyLatch.getCount()
                );*/

                startLatch.countDown();

                int cancelledCount = 0;
                int alreadyCancelledCount = 0;
                int notFoundCount = 0;

                for (Future<CancellationResult> future : futures) {
                    CancellationResult result = future.get(5, TimeUnit.SECONDS);
                        switch (result) {
                                case CANCELLED:
                                        cancelledCount++;
                                        break;
                                case ALREADY_CANCELLED:
                                        alreadyCancelledCount++;
                                        break;
                                case NOT_FOUND:
                                        notFoundCount++;
                                        break;
                        }
                }

                assertEquals(1, cancelledCount);
                assertEquals(numberOfThreads - 1, alreadyCancelledCount);
                assertEquals(0, notFoundCount);

                assertEquals(
                ReservationStatus.CANCELLED,
                service.findReservationById(
                        reservation.getId()
                ).get().getStatus()
                );

                Reservation newReservation =
                        service.reserve(CarType.SEDAN, START, 2);

                assertSame(
                reservation.getCar(),
                newReservation.getCar()
                );

        } finally {
                executor.shutdownNow();
        }
    }
}
