package com.camel.apache.learning.models;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class FlightDetails {
    private String flightNumber;
    private String departureAirport;
    private String arrivalAirport;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String status;
    private AircraftInfo aircraft;

    @Getter
    @Setter
    public static class AircraftInfo {
        private String model;
        private String registrationNumber;
        private int capacity;
    }
}
