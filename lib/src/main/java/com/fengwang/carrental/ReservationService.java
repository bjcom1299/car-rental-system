package com.fengwang.carrental;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface ReservationService {

    Reservation reserve(
        CarType carType,
        LocalDateTime start,
        int numberOfDays
    );

    Optional<Reservation> findReservationById(UUID id);

    CancellationResult cancelReservation(UUID id);
}
