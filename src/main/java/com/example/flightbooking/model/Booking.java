package com.example.flightbooking.model;

import java.time.Instant;
import java.util.UUID;

public class Booking {

    private final UUID id;
    private final String flightNumber;
    private final String passengerName;
    private final String passengerEmail;
    private final int seatCount;
    private final Instant createdAt;
    private BookingStatus status;

    public Booking(UUID id,
                   String flightNumber,
                   String passengerName,
                   String passengerEmail,
                   int seatCount,
                   Instant createdAt,
                   BookingStatus status) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.passengerName = passengerName;
        this.passengerEmail = passengerEmail;
        this.seatCount = seatCount;
        this.createdAt = createdAt;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getPassengerEmail() {
        return passengerEmail;
    }

    public int getSeatCount() {
        return seatCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}
