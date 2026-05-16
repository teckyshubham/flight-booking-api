package com.example.flightbooking.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

public class Booking {

    private final UUID id;
    private final String flightNumber;
    private final String passengerName;
    private final String passengerEmail;
    private final int seatCount;
    private final Instant createdAt;
    private final AtomicReference<BookingStatus> status;

    public Booking(UUID id,
                   String flightNumber,
                   String passengerName,
                   String passengerEmail,
                   int seatCount,
                   Instant createdAt,
                   BookingStatus status) {
        this.id = Objects.requireNonNull(id, "id");
        this.flightNumber = Objects.requireNonNull(flightNumber, "flightNumber");
        this.passengerName = Objects.requireNonNull(passengerName, "passengerName");
        this.passengerEmail = Objects.requireNonNull(passengerEmail, "passengerEmail");
        this.seatCount = seatCount;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.status = new AtomicReference<>(Objects.requireNonNull(status, "status"));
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
        return status.get();
    }

    /**
     * Atomically transitions this booking from {@link BookingStatus#CONFIRMED}
     * to {@link BookingStatus#CANCELLED}. Returns {@code true} on success and
     * {@code false} if the booking was already cancelled. The CAS guarantees
     * that exactly one cancellation attempt per booking ever takes effect, so
     * seats cannot be released twice.
     */
    public boolean tryCancel() {
        return status.compareAndSet(BookingStatus.CONFIRMED, BookingStatus.CANCELLED);
    }
}
