package com.fengwang.carrental;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.UUID;


import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.Future;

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

    @Test
    void multipleThreadsShouldNotDoubleBookSameCar() throws Exception {

        Car car = new Car("CAR-001", CarType.SEDAN);

        CarRentalService service =
                new CarRentalService(Arrays.asList(car));

        int numberOfThreads = 10;

        // this is the start signal for all threads
        CountDownLatch startLatch = new CountDownLatch(1);

        CountDownLatch doneLatch = new CountDownLatch(numberOfThreads);

        AtomicInteger successes = new AtomicInteger(0);
        AtomicInteger failures = new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();

        // 1. create thread pool
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        // 2. make 10 threads ready
        // 3. release them at approximately the same time
        // 4. each calls service.reserve(...)
        // 5. count successes and failures
        for (int i = 0; i < numberOfThreads; i++) { // 10 threads, 10 tasks
            Future<?> future = executor.submit(() -> {
                try {
                    startLatch.await(); // wait for the start signal
                    // service.reserve(CarType.SEDAN, START, 1);
                    Reservation reservation =
                        service.reserve(CarType.SEDAN, START, 1);
                    assertSame(reservation,
                        service.findReservationById(reservation.getId()).get());
                    successes.incrementAndGet();
                } catch (NoCarAvailableException e) {
                    failures.incrementAndGet();
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
                finally {
                    doneLatch.countDown();  // finally, count down the done latch
                }
            });
            futures.add(future);
        }

        try {
            // release all threads at the same time
            startLatch.countDown();
            // wait for all threads to finish
            doneLatch.await();

            for (Future<?> future : futures) {
                future.get();
            }
        }
        finally {

            executor.shutdown(); // shut down the thread pool
        }
         // 7. assert:
        //       success == 1
        //       failure == 9
        assertEquals(1, successes.get());
        assertEquals(numberOfThreads - 1, failures.get());
    }
    @Test
    void findsReservationById() {

        CarRentalService service = new CarRentalService(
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

        CarRentalService service = new CarRentalService(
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

        CarRentalService service = new CarRentalService(
                Collections.singletonList(
                new Car("SEDAN-1", CarType.SEDAN)
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> service.findReservationById(null)
        );
    }
}
