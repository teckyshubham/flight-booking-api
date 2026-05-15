package com.example.flightbooking.exception;

public class InsufficientSeatsException extends RuntimeException {

    public InsufficientSeatsException(String flightNumber, int requested, int available) {
        super("Not enough seats on flight " + flightNumber
                + ": requested " + requested + ", available " + available);
    }
}
