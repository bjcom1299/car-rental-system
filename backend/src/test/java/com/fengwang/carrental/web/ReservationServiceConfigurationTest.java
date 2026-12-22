package com.fengwang.carrental.web;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fengwang.carrental.CarRentalService;
import com.fengwang.carrental.ReservationService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
class ReservationServiceConfigurationTest {

    private final ApplicationContext context;
    private final ReservationService reservationService;

    @Autowired
    ReservationServiceConfigurationTest(
            ApplicationContext context,
            ReservationService reservationService) {

        this.context = context;
        this.reservationService = reservationService;
    }

    @Test
    void registersSingletonReservationService() {

        assertTrue(
            reservationService instanceof CarRentalService
        );

        assertSame(
            reservationService,
            context.getBean(ReservationService.class)
        );
    }
}
