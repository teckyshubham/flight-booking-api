package com.example.flightbooking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateBookingRequest {

    @NotBlank
    @Pattern(regexp = "^[A-Z0-9]{2,3}\\d{1,4}$",
            message = "must be an IATA-style flight number, e.g. AI101")
    private String flightNumber;

    @NotBlank
    @Size(max = 100)
    private String passengerName;

    @NotBlank
    @Email
    @Size(max = 254)
    private String passengerEmail;

    /** Maximum 9 seats per booking, matching the typical PNR limit. */
    @Min(value = 1, message = "must be at least 1")
    @Max(value = 9, message = "must not exceed 9")
    private int seatCount;

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getPassengerEmail() {
        return passengerEmail;
    }

    public void setPassengerEmail(String passengerEmail) {
        this.passengerEmail = passengerEmail;
    }

    public int getSeatCount() {
        return seatCount;
    }

    public void setSeatCount(int seatCount) {
        this.seatCount = seatCount;
    }
}
