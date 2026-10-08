# Car Rental System

A small in-memory car rental reservation system implemented in Java 8 and tested with JUnit 5.

## Requirements

The system:

- supports sedan, SUV, and van car types;
- maintains a limited fleet of each type;
- accepts a requested car type, start date and time, and number of rental days;
- assigns an available car of the requested type;
- prevents overlapping reservations for the same car;
- returns a confirmed reservation or throws `NoCarAvailableException`;
- includes unit tests covering the required behavior and edge cases.

## Design

The main classes are:

- `CarType` — defines the supported car categories.
- `Car` — immutable representation of a uniquely identified vehicle.
- `RentalPeriod` — immutable value object responsible for duration and overlap rules.
- `Reservation` — immutable association between a car and a rental period.
- `CarRentalService` — validates the fleet and coordinates availability checking and reservation creation.
- `NoCarAvailableException` — represents the failure to find an available matching car.
- `CarRentalDemo` — demonstrates the complete reservation workflow.

## Rental-period rule

Rental periods use half-open intervals:

```text
[start, end)
```

Two periods overlap when:

```text
first.start < second.end
AND
second.start < first.end
```

Therefore, a reservation ending exactly when another begins does not overlap.

For example:

```text
[October 10 10:00, October 12 10:00)
[October 12 10:00, October 13 10:00)
```

These two reservations can use the same car.

## Assumptions

- A rental must be at least one whole day.
- A rental of `N` days ends at the same local time `N` calendar days after the start.
- Car IDs are trimmed and must be nonempty and unique.
- When several matching cars are available, the first one in fleet order is selected.
- Data is held in memory and is not retained after the application stops.
- `LocalDateTime` is sufficient for the single-location scope of this exercise.

## Build and test

The Gradle wrapper is included, so a separate Gradle installation is not required.

From the project root, run:

```bash
./gradlew clean test
```

The HTML test report is generated at:

```text
lib/build/reports/tests/test/index.html
```

## Run the demo

```bash
./gradlew run
```

Example output:

```text
Reservation confirmed
Car ID: SEDAN-1
Car type: SEDAN
Start: 2026-10-10T10:00
End: 2026-10-12T10:00
```

## Concurrency

`CarRentalService.reserve()` is synchronized so that availability checking and reservation creation are atomic within one service instance and one JVM.

For a production deployment with multiple application instances, cars and reservations would be stored in a shared database. The availability check and insertion would execute in one database transaction with appropriate row-level locking to prevent double booking.

## Production scalability

A production implementation could use:

- stateless application instances behind a load balancer;
- MariaDB/InnoDB for shared persistent state;
- indexes on car type and reservation car/time fields;
- database transactions and row-level locking;
- idempotency keys for safely retried requests;
- bounded application-thread and database-connection pools;
- metrics for reservation latency, failures, lock waits, and connection usage.

The submitted implementation intentionally remains small and focused on the stated requirements.