package com.example.flightbooking.exception;

import java.util.UUID;

public class BookingAlreadyCancelledException extends RuntimeException {

    public BookingAlreadyCancelledException(UUID id) {
        super("Booking is already cancelled: " + id);
    }
}
