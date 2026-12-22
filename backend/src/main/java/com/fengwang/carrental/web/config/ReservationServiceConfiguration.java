package com.fengwang.carrental.web.config;

import java.util.Arrays;
import java.util.List;

import com.fengwang.carrental.Car;
import com.fengwang.carrental.CarType;
import com.fengwang.carrental.CarRentalService;
import com.fengwang.carrental.ReservationService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReservationServiceConfiguration {

    @Bean
    public ReservationService reservationService() {

        List<Car> cars = Arrays.asList(
            new Car("SEDAN-1", CarType.SEDAN),
            new Car("SEDAN-2", CarType.SEDAN),
            new Car("SUV-1", CarType.SUV)
        );

        return new CarRentalService(cars);
    }
}
