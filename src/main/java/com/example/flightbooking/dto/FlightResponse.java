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

    public FlightResponse(String flightNumber,
                          String origin,
                          String destination,
                          Instant departureTime,
                          int totalSeats,
                          int availableSeats) {
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
    }

    public static FlightResponse from(Flight flight, int availableSeats) {
        return new FlightResponse(
                flight.getFlightNumber(),
                flight.getOrigin(),
                flight.getDestination(),
                flight.getDepartureTime(),
                flight.getTotalSeats(),
                availableSeats);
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
