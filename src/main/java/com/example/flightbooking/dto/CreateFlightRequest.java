package com.example.flightbooking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class CreateFlightRequest {

    /** IATA-style flight number, e.g. AI101, 6E2345. */
    @NotBlank
    @Pattern(regexp = "^[A-Z0-9]{2,3}\\d{1,4}$",
            message = "must be an IATA-style flight number, e.g. AI101")
    private String flightNumber;

    @NotBlank
    @Size(min = 3, max = 3, message = "must be a 3-letter IATA airport code")
    @Pattern(regexp = "^[A-Z]{3}$", message = "must be uppercase letters")
    private String origin;

    @NotBlank
    @Size(min = 3, max = 3, message = "must be a 3-letter IATA airport code")
    @Pattern(regexp = "^[A-Z]{3}$", message = "must be uppercase letters")
    private String destination;

    @Future
    private Instant departureTime;

    @Min(value = 1, message = "must be at least 1")
    @Max(value = 1000, message = "must not exceed 1000")
    private int totalSeats;

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public Instant getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(Instant departureTime) {
        this.departureTime = departureTime;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }
}
