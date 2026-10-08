package com.fengwang.carrental;

public final class Car {
    private final String id;
    private final CarType type;

    public Car(String id, CarType type) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Car id must not be empty");
        }

        if (type == null) {
            throw new IllegalArgumentException("Car type must not be null");
        }

        this.id = id.trim();
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public CarType getType() {
        return type;
    }
}