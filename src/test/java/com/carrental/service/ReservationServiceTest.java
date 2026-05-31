package com.carrental.service;

import com.carrental.domain.CarType;
import com.carrental.domain.Reservation;
import com.carrental.exception.CarUnavailableException;
import com.carrental.repository.InMemoryReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {

    private static final LocalDateTime JUN_1 = LocalDateTime.of(2025, 6, 1, 10, 0);
    private static final LocalDateTime JUN_5 = LocalDateTime.of(2025, 6, 5, 10, 0);

    private ReservationService service;

    @BeforeEach
    void setUp() {
        service = new ReservationServiceImpl(new InMemoryReservationRepository());
    }

    @Test
    void reserve_returnsReservationWithCorrectDetails() {
        Reservation r = service.reserve(CarType.SEDAN, JUN_1, 3);

        assertNotNull(r.getId());
        assertEquals(CarType.SEDAN, r.getCarType());
        assertEquals(JUN_1, r.getStartDateTime());
        assertEquals(JUN_1.plusDays(3), r.getEndDateTime());
    }

    @Test
    void reserve_worksForAllThreeCarTypes() {
        assertNotNull(service.reserve(CarType.SEDAN, JUN_1, 2));
        assertNotNull(service.reserve(CarType.SUV,   JUN_1, 2));
        assertNotNull(service.reserve(CarType.VAN,   JUN_1, 2));
    }

    @Test
    void reserve_throwsWhenFleetIsExhausted() {
        service.reserve(CarType.VAN, JUN_1, 5);

        assertThrows(CarUnavailableException.class,
                () -> service.reserve(CarType.VAN, JUN_1, 5));
    }

    @Test
    void reserve_blocksOverlappingBooking() {
        service.reserve(CarType.VAN, JUN_1, 9);

        assertThrows(CarUnavailableException.class,
                () -> service.reserve(CarType.VAN, JUN_1, 5));
    }

    @Test
    void reserve_allowsBookingWhenWindowDoesNotOverlap() {
        service.reserve(CarType.VAN, JUN_1, 4);

        assertDoesNotThrow(() -> service.reserve(CarType.VAN, JUN_5, 5));
    }
}