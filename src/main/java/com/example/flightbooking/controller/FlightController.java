package com.example.flightbooking.controller;

import com.example.flightbooking.dto.CreateFlightRequest;
import com.example.flightbooking.dto.FlightResponse;
import com.example.flightbooking.model.Flight;
import com.example.flightbooking.service.FlightService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @PostMapping
    public ResponseEntity<FlightResponse> createFlight(
            @Valid @RequestBody CreateFlightRequest request) {
        Flight created = flightService.createFlight(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{flightNumber}")
                .buildAndExpand(created.getFlightNumber())
                .toUri();
        // A freshly registered flight has all seats available.
        FlightResponse body = FlightResponse.from(created, created.getTotalSeats());
        return ResponseEntity.created(location).body(body);
    }
}
