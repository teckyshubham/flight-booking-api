package com.example.flightbooking.repository;

import com.example.flightbooking.model.Flight;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class FlightRepository {

    private final ConcurrentMap<String, Flight> flights = new ConcurrentHashMap<>();

    public Flight save(Flight flight) {
        Flight existing = flights.putIfAbsent(flight.getFlightNumber(), flight);
        if (existing != null) {
            throw new IllegalStateException(
                    "Flight already exists: " + flight.getFlightNumber());
        }
        return flight;
    }

    public Optional<Flight> findByFlightNumber(String flightNumber) {
        return Optional.ofNullable(flights.get(flightNumber));
    }
}
