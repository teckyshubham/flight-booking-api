package com.example.flightbooking.dto;

import com.example.flightbooking.model.Flight;

import java.time.Instant;

public class FlightResponse {

    private final String flightNumber;
    private final String origin;
    private final String destination;
    private final Instant departureTime;
    private final int totalSeats;
    private final int availableSeats;

    public FlightResponse(Flight flight) {
        this.flightNumber = flight.getFlightNumber();
        this.origin = flight.getOrigin();
        this.destination = flight.getDestination();
        this.departureTime = flight.getDepartureTime();
        this.totalSeats = flight.getTotalSeats();
        this.availableSeats = flight.getAvailableSeats();
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public Instant getDepartureTime() {
        return departureTime;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }
}
