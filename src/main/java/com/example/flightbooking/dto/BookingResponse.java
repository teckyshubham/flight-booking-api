package com.example.flightbooking.dto;

import com.example.flightbooking.model.Booking;
import com.example.flightbooking.model.BookingStatus;

import java.time.Instant;
import java.util.UUID;

public class BookingResponse {

    private final UUID id;
    private final String flightNumber;
    private final String passengerName;
    private final String passengerEmail;
    private final int seatCount;
    private final BookingStatus status;
    private final Instant createdAt;

    public BookingResponse(Booking booking) {
        this.id = booking.getId();
        this.flightNumber = booking.getFlightNumber();
        this.passengerName = booking.getPassengerName();
        this.passengerEmail = booking.getPassengerEmail();
        this.seatCount = booking.getSeatCount();
        this.status = booking.getStatus();
        this.createdAt = booking.getCreatedAt();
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

    public BookingStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
