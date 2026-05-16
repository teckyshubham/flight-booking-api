package com.example.flightbooking.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable description of a flight. Mutable seat availability lives in
 * {@link com.example.flightbooking.service.SeatInventory}, which keeps the
 * domain entity free of concurrency concerns.
 */
public final class Flight {

    private final String flightNumber;
    private final String origin;
    private final String destination;
    private final Instant departureTime;
    private final int totalSeats;

    public Flight(String flightNumber,
                  String origin,
                  String destination,
                  Instant departureTime,
                  int totalSeats) {
        this.flightNumber = Objects.requireNonNull(flightNumber, "flightNumber");
        this.origin = Objects.requireNonNull(origin, "origin");
        this.destination = Objects.requireNonNull(destination, "destination");
        this.departureTime = Objects.requireNonNull(departureTime, "departureTime");
        if (totalSeats <= 0) {
            throw new IllegalArgumentException("totalSeats must be positive");
        }
        this.totalSeats = totalSeats;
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
}
