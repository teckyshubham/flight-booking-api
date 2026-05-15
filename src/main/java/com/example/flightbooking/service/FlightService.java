package com.example.flightbooking.service;

import com.example.flightbooking.dto.CreateFlightRequest;
import com.example.flightbooking.exception.DuplicateFlightException;
import com.example.flightbooking.model.Flight;
import com.example.flightbooking.repository.FlightRepository;
import org.springframework.stereotype.Service;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public Flight createFlight(CreateFlightRequest request) {
        if (flightRepository.findByFlightNumber(request.getFlightNumber()).isPresent()) {
            throw new DuplicateFlightException(request.getFlightNumber());
        }
        Flight flight = new Flight(
                request.getFlightNumber(),
                request.getOrigin(),
                request.getDestination(),
                request.getDepartureTime(),
                request.getTotalSeats());
        return flightRepository.save(flight);
    }
}
