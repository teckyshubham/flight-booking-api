package com.example.flightbooking.model;

import java.time.Instant;
import java.util.Objects;

public class Flight {

    private final String flightNumber;
    private final String origin;
    private final String destination;
    private final Instant departureTime;
    private final int totalSeats;
    private int availableSeats;

    public Flight(String flightNumber,
                  String origin,
                  String destination,
                  Instant departureTime,
                  int totalSeats) {
        this.flightNumber = Objects.requireNonNull(flightNumber, "flightNumber");
        this.origin = Objects.requireNonNull(origin, "origin");
        this.destination = Objects.requireNonNull(destination, "destination");
        this.departureTime = Objects.requireNonNull(departureTime, "departureTime");
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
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

    public void decrementAvailableSeats(int n) {
        this.availableSeats -= n;
    }

    public void incrementAvailableSeats(int n) {
        this.availableSeats += n;
    }
}
