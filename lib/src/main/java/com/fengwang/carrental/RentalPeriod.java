package com.fengwang.carrental;

import java.time.LocalDateTime;
import java.util.Objects;

public final class RentalPeriod {
    private final LocalDateTime start;
    private final LocalDateTime end;

    public RentalPeriod(
            LocalDateTime start,
            int numberOfDays) {

        this.start = Objects.requireNonNull(
                start, "Start time must not be null");

        if (numberOfDays <= 0) {
            throw new IllegalArgumentException(
                    "Number of days must be greater than zero");
        }

        this.end = this.start.plusDays(numberOfDays);
    }

    public boolean overlaps(RentalPeriod other) {
        Objects.requireNonNull(
                other, "Other rental period must not be null");

        return this.start.isBefore(other.end)
                && other.start.isBefore(this.end);
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }
}