package com.example.flightbooking.service;

import com.example.flightbooking.dto.CreateBookingRequest;
import com.example.flightbooking.dto.CreateFlightRequest;
import com.example.flightbooking.exception.BookingAlreadyCancelledException;
import com.example.flightbooking.exception.BookingNotFoundException;
import com.example.flightbooking.exception.FlightNotFoundException;
import com.example.flightbooking.exception.InsufficientSeatsException;
import com.example.flightbooking.model.Booking;
import com.example.flightbooking.model.BookingStatus;
import com.example.flightbooking.repository.BookingRepository;
import com.example.flightbooking.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingServiceTest {

    private static final String FLIGHT = "AI101";

    private FlightRepository flightRepository;
    private BookingRepository bookingRepository;
    private SeatInventory seatInventory;
    private FlightService flightService;
    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        flightRepository = new FlightRepository();
        bookingRepository = new BookingRepository();
        seatInventory = new SeatInventory();
        Clock fixed = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        flightService = new FlightService(flightRepository, seatInventory);
        bookingService = new BookingService(flightRepository, bookingRepository, seatInventory, fixed);
    }

    private void registerFlight(int totalSeats) {
        CreateFlightRequest req = new CreateFlightRequest();
        req.setFlightNumber(FLIGHT);
        req.setOrigin("BLR");
        req.setDestination("DEL");
        req.setDepartureTime(Instant.parse("2027-01-01T00:00:00Z"));
        req.setTotalSeats(totalSeats);
        flightService.createFlight(req);
    }

    private CreateBookingRequest bookingRequest(int seats) {
        CreateBookingRequest req = new CreateBookingRequest();
        req.setFlightNumber(FLIGHT);
        req.setPassengerName("Ada Lovelace");
        req.setPassengerEmail("ada@example.com");
        req.setSeatCount(seats);
        return req;
    }

    @Test
    void books_seats_and_decrements_inventory() {
        registerFlight(5);

        Booking booking = bookingService.book(bookingRequest(2));

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(booking.getSeatCount()).isEqualTo(2);
        assertThat(seatInventory.available(FLIGHT)).isEqualTo(3);
    }

    @Test
    void rejects_booking_when_flight_does_not_exist() {
        assertThatThrownBy(() -> bookingService.book(bookingRequest(1)))
                .isInstanceOf(FlightNotFoundException.class);
    }

    @Test
    void rejects_booking_when_not_enough_seats() {
        registerFlight(1);

        assertThatThrownBy(() -> bookingService.book(bookingRequest(2)))
                .isInstanceOf(InsufficientSeatsException.class);
        // Inventory must not have been decremented on a failed reservation.
        assertThat(seatInventory.available(FLIGHT)).isEqualTo(1);
    }

    @Test
    void cancels_booking_and_releases_seats() {
        registerFlight(5);
        Booking booking = bookingService.book(bookingRequest(2));

        bookingService.cancel(booking.getId());

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(seatInventory.available(FLIGHT)).isEqualTo(5);
    }

    @Test
    void cancelling_a_cancelled_booking_throws() {
        registerFlight(5);
        Booking booking = bookingService.book(bookingRequest(1));
        bookingService.cancel(booking.getId());

        assertThatThrownBy(() -> bookingService.cancel(booking.getId()))
                .isInstanceOf(BookingAlreadyCancelledException.class);
    }

    @Test
    void cancelling_unknown_booking_throws() {
        assertThatThrownBy(() -> bookingService.cancel(UUID.randomUUID()))
                .isInstanceOf(BookingNotFoundException.class);
    }

    @Test
    void concurrent_bookings_never_overbook_the_flight() throws Exception {
        int totalSeats = 5;
        int attempts = 200;
        registerFlight(totalSeats);

        ExecutorService pool = Executors.newFixedThreadPool(32);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(attempts);
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger overbookingRejections = new AtomicInteger();

        try {
            for (int i = 0; i < attempts; i++) {
                pool.submit(() -> {
                    try {
                        start.await();
                        bookingService.book(bookingRequest(1));
                        successes.incrementAndGet();
                    } catch (InsufficientSeatsException e) {
                        overbookingRejections.incrementAndGet();
                    } catch (Exception e) {
                        // any other exception is a real failure for the test
                        throw new RuntimeException(e);
                    } finally {
                        done.countDown();
                    }
                });
            }

            start.countDown();
            assertThat(done.await(10, TimeUnit.SECONDS))
                    .as("all booking attempts should finish in time").isTrue();
        } finally {
            pool.shutdownNow();
        }

        assertThat(successes.get()).isEqualTo(totalSeats);
        assertThat(overbookingRejections.get()).isEqualTo(attempts - totalSeats);
        assertThat(seatInventory.available(FLIGHT)).isZero();
    }
}
