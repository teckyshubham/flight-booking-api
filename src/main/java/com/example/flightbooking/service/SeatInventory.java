package com.example.flightbooking.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe seat counter, keyed by flight number. Reservations use a
 * compare-and-set loop so concurrent {@link #tryReserve(String, int)} calls on
 * the same flight cannot together exceed capacity. Cancellations release seats
 * with a plain atomic add. The inventory is the single source of truth for
 * available seats; the {@link com.example.flightbooking.model.Flight} entity
 * stays immutable.
 */
@Component
public class SeatInventory {

    private final ConcurrentMap<String, AtomicInteger> seats = new ConcurrentHashMap<>();

    public void initialize(String flightNumber, int totalSeats) {
        AtomicInteger existing = seats.putIfAbsent(flightNumber, new AtomicInteger(totalSeats));
        if (existing != null) {
            throw new IllegalStateException(
                    "Seat inventory already initialized for flight " + flightNumber);
        }
    }

    public int available(String flightNumber) {
        return counterFor(flightNumber).get();
    }

    /**
     * Atomically reserve {@code n} seats. Returns {@code true} if the seats
     * were taken, {@code false} if not enough were available. Lock-free.
     */
    public boolean tryReserve(String flightNumber, int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("seat count must be positive");
        }
        AtomicInteger counter = counterFor(flightNumber);
        while (true) {
            int current = counter.get();
            if (current < n) {
                return false;
            }
            if (counter.compareAndSet(current, current - n)) {
                return true;
            }
        }
    }

    public void release(String flightNumber, int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("seat count must be positive");
        }
        counterFor(flightNumber).addAndGet(n);
    }

    private AtomicInteger counterFor(String flightNumber) {
        AtomicInteger counter = seats.get(flightNumber);
        if (counter == null) {
            throw new IllegalStateException(
                    "No seat inventory for flight " + flightNumber);
        }
        return counter;
    }
}
