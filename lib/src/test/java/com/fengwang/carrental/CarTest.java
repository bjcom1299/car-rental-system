package com.fengwang.carrental;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CarTest {

    @Test
    void trimsLeadingAndTrailingSpacesFromId() {
        Car first = new Car(
                "SEDAN-1",
                CarType.SEDAN);

        Car second = new Car(
                " SEDAN-1 ",
                CarType.SEDAN);

        assertEquals(first.getId(), second.getId());
        assertEquals("SEDAN-1", second.getId());
    }

    @Test
    void rejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Car(null, CarType.SEDAN));
    }

    @Test
    void rejectsBlankId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Car("   ", CarType.SEDAN));
    }

    @Test
    void rejectsNullType() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Car("SEDAN-1", null));
    }
}