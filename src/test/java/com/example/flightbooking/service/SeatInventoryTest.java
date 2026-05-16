package com.example.flightbooking.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SeatInventoryTest {

    @Test
    void initialize_then_reserve_and_release() {
        SeatInventory inventory = new SeatInventory();
        inventory.initialize("AI101", 3);

        assertThat(inventory.available("AI101")).isEqualTo(3);
        assertThat(inventory.tryReserve("AI101", 2)).isTrue();
        assertThat(inventory.available("AI101")).isEqualTo(1);
        assertThat(inventory.tryReserve("AI101", 2)).isFalse();
        inventory.release("AI101", 2);
        assertThat(inventory.available("AI101")).isEqualTo(3);
    }

    @Test
    void cannot_initialize_same_flight_twice() {
        SeatInventory inventory = new SeatInventory();
        inventory.initialize("AI101", 3);
        assertThatThrownBy(() -> inventory.initialize("AI101", 5))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejects_zero_or_negative_reservation() {
        SeatInventory inventory = new SeatInventory();
        inventory.initialize("AI101", 3);
        assertThatThrownBy(() -> inventory.tryReserve("AI101", 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> inventory.release("AI101", -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void operations_on_unknown_flight_throw() {
        SeatInventory inventory = new SeatInventory();
        assertThatThrownBy(() -> inventory.tryReserve("XX999", 1))
                .isInstanceOf(IllegalStateException.class);
    }
}
