package com.fengwang.carrental;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class RentalPeriodTest {

    @Test
    void calculatesEndFromNumberOfDays() {
        LocalDateTime start =
                LocalDateTime.of(2026, 10, 10, 10, 30);

        RentalPeriod period = new RentalPeriod(start, 3);

        assertEquals(start.plusDays(3), period.getEnd());
    }

    @Test
    void overlappingPeriodsReturnTrue() {
        RentalPeriod first = new RentalPeriod(
                LocalDateTime.of(2026, 10, 10, 10, 0), 2);

        RentalPeriod second = new RentalPeriod(
                LocalDateTime.of(2026, 10, 11, 10, 0), 1);

        assertTrue(first.overlaps(second));
        assertTrue(second.overlaps(first));
    }

    @Test
    void adjacentPeriodsDoNotOverlap() {
        RentalPeriod first = new RentalPeriod(
                LocalDateTime.of(2026, 10, 10, 10, 0), 2);

        RentalPeriod second = new RentalPeriod(
                LocalDateTime.of(2026, 10, 12, 10, 0), 1);

        assertFalse(first.overlaps(second));
        assertFalse(second.overlaps(first));
    }

    @Test
    void rejectsZeroRentalDays() {
        LocalDateTime start =
                LocalDateTime.of(2026, 10, 10, 10, 0);

        assertThrows(
                IllegalArgumentException.class,
                () -> new RentalPeriod(start, 0));
    }

    @Test
    void rejectsNegativeRentalDays() {
        LocalDateTime start =
                LocalDateTime.of(2026, 10, 10, 10, 0);

        assertThrows(
                IllegalArgumentException.class,
                () -> new RentalPeriod(start, -1));
    }

    @Test
    void rejectsNullStartTime() {
        assertThrows(
                NullPointerException.class,
                () -> new RentalPeriod(null, 1));
    }

    @Test
    void rejectsNullPeriodWhenCheckingOverlap() {
        RentalPeriod period = new RentalPeriod(
                LocalDateTime.of(2026, 10, 10, 10, 0), 1);

        assertThrows(
                NullPointerException.class,
                () -> period.overlaps(null));
    }
}