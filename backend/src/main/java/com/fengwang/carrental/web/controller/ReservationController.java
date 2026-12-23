package com.fengwang.carrental.web.controller;

import java.net.URI;

import javax.validation.Valid;

import com.fengwang.carrental.CancellationResult;
import com.fengwang.carrental.NoCarAvailableException;
import com.fengwang.carrental.Reservation;
import com.fengwang.carrental.ReservationService;
import com.fengwang.carrental.web.dto.CreateReservationRequest;
import com.fengwang.carrental.web.dto.ReservationOperation;
import com.fengwang.carrental.web.dto.ReservationOperationRequest;
import com.fengwang.carrental.web.dto.ReservationResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(
            ReservationService reservationService) {

        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request) {

        Reservation reservation;

        try {
            reservation = reservationService.reserve(
                request.getCarType(),
                request.getStartDateTime(),
                request.getNumberOfDays()
            );
        } catch (NoCarAvailableException e) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No car available for the requested period",
                e
            );
        }

        ReservationResponse response = toResponse(reservation);

        URI location = URI.create(
            "/api/reservations/" + reservation.getId()
        );

        return ResponseEntity.created(location).body(response);
    }

    private ReservationResponse toResponse(Reservation reservation) {

        return new ReservationResponse(
            reservation.getId(),
            reservation.getCar().getId(),
            reservation.getCar().getType(),
            reservation.getRentalPeriod().getStart(),
            reservation.getRentalPeriod().getEnd(),
            reservation.getStatus()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservation(
            @PathVariable("id") UUID id) {

        Reservation reservation =
            reservationService.findReservationById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Reservation not found"
                ));

        return ResponseEntity.ok(toResponse(reservation));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable("id") UUID id,
            @Valid @RequestBody ReservationOperationRequest request) {

        if (request.getOperation() != ReservationOperation.CANCEL) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Unsupported reservation operation"
            );
        }

        CancellationResult result =
            reservationService.cancelReservation(id);

        switch (result) {

            case CANCELLED:
            case ALREADY_CANCELLED:

                Reservation reservation =
                    reservationService.findReservationById(id)
                        .orElseThrow(() -> new IllegalStateException(
                            "Reservation missing after cancellation"
                        ));

                return ResponseEntity.ok(toResponse(reservation));

            case NOT_FOUND:
                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Reservation not found"
                );

            default:
                throw new IllegalStateException(
                    "Unexpected cancellation result: " + result
                );
        }
    }
}
