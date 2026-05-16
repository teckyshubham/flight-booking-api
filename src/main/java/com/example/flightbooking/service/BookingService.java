package com.example.flightbooking.service;

import com.example.flightbooking.dto.CreateBookingRequest;
import com.example.flightbooking.exception.BookingAlreadyCancelledException;
import com.example.flightbooking.exception.BookingNotFoundException;
import com.example.flightbooking.exception.FlightNotFoundException;
import com.example.flightbooking.exception.InsufficientSeatsException;
import com.example.flightbooking.model.Booking;
import com.example.flightbooking.model.BookingStatus;
import com.example.flightbooking.model.Flight;
import com.example.flightbooking.repository.BookingRepository;
import com.example.flightbooking.repository.FlightRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class BookingService {

    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;

    public BookingService(FlightRepository flightRepository,
                          BookingRepository bookingRepository) {
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
    }

    public Booking book(CreateBookingRequest request) {
        Flight flight = flightRepository.findByFlightNumber(request.getFlightNumber())
                .orElseThrow(() -> new FlightNotFoundException(request.getFlightNumber()));

        // Synchronize on the flight to make the check-then-act atomic so that
        // two concurrent requests cannot together exceed the flight capacity.
        synchronized (flight) {
            if (flight.getAvailableSeats() < request.getSeatCount()) {
                throw new InsufficientSeatsException(
                        request.getFlightNumber(),
                        request.getSeatCount(),
                        flight.getAvailableSeats());
            }
            flight.decrementAvailableSeats(request.getSeatCount());
        }

        Booking booking = new Booking(
                UUID.randomUUID(),
                request.getFlightNumber(),
                request.getPassengerName(),
                request.getPassengerEmail(),
                request.getSeatCount(),
                Instant.now(),
                BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    public void cancel(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BookingAlreadyCancelledException(bookingId);
        }

        Flight flight = flightRepository.findByFlightNumber(booking.getFlightNumber())
                .orElseThrow(() -> new FlightNotFoundException(booking.getFlightNumber()));

        // Releasing seats and flipping booking status must be atomic relative to
        // other bookings/cancellations on the same flight.
        synchronized (flight) {
            if (booking.getStatus() == BookingStatus.CANCELLED) {
                throw new BookingAlreadyCancelledException(bookingId);
            }
            flight.incrementAvailableSeats(booking.getSeatCount());
            booking.setStatus(BookingStatus.CANCELLED);
        }

        bookingRepository.save(booking);
    }
}
