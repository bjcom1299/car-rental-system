package com.fengwang.carrental;

public final class NoCarAvailableException extends RuntimeException {

    public NoCarAvailableException(CarType carType) {
        super("No " + carType + " car is available for the requested period");
    }
}