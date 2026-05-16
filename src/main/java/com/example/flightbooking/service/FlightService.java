package com.example.flightbooking.service;

import com.example.flightbooking.dto.CreateFlightRequest;
import com.example.flightbooking.exception.DuplicateFlightException;
import com.example.flightbooking.model.Flight;
import com.example.flightbooking.repository.FlightRepository;
import org.springframework.stereotype.Service;

@Service
public class FlightService {

    private final FlightRepository flightRepository;
    private final SeatInventory seatInventory;

    public FlightService(FlightRepository flightRepository, SeatInventory seatInventory) {
        this.flightRepository = flightRepository;
        this.seatInventory = seatInventory;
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
        Flight saved = flightRepository.save(flight);
        seatInventory.initialize(saved.getFlightNumber(), saved.getTotalSeats());
        return saved;
    }
}
