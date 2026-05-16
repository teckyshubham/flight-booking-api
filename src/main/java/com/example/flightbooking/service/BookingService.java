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

import java.time.Clock;
import java.util.UUID;

@Service
public class BookingService {

    private final FlightRepository flightRepository;
    private final BookingRepository bookingRepository;
    private final SeatInventory seatInventory;
    private final Clock clock;

    public BookingService(FlightRepository flightRepository,
                          BookingRepository bookingRepository,
                          SeatInventory seatInventory,
                          Clock clock) {
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
        this.seatInventory = seatInventory;
        this.clock = clock;
    }

    /**
     * Books {@code seatCount} seats on the requested flight. The check-and-
     * decrement is performed atomically by {@link SeatInventory#tryReserve},
     * so concurrent calls on the same flight cannot together exceed capacity.
     */
    public Booking book(CreateBookingRequest request) {
        Flight flight = flightRepository.findByFlightNumber(request.getFlightNumber())
                .orElseThrow(() -> new FlightNotFoundException(request.getFlightNumber()));

        if (!seatInventory.tryReserve(flight.getFlightNumber(), request.getSeatCount())) {
            throw new InsufficientSeatsException(
                    flight.getFlightNumber(),
                    request.getSeatCount(),
                    seatInventory.available(flight.getFlightNumber()));
        }

        Booking booking = new Booking(
                UUID.randomUUID(),
                flight.getFlightNumber(),
                request.getPassengerName(),
                request.getPassengerEmail(),
                request.getSeatCount(),
                clock.instant(),
                BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    /**
     * Cancels the booking and releases its seats back to the flight. A double-
     * cancel is impossible because {@link Booking#tryCancel()} uses a CAS to
     * flip status; only the winner releases seats.
     */
    public void cancel(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        if (!booking.tryCancel()) {
            throw new BookingAlreadyCancelledException(bookingId);
        }

        seatInventory.release(booking.getFlightNumber(), booking.getSeatCount());
        bookingRepository.save(booking);
    }
}
