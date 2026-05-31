package com.carrental.service;

import com.carrental.domain.CarType;
import com.carrental.domain.Reservation;
import com.carrental.exception.CarUnavailableException;
import com.carrental.repository.ReservationRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

public class ReservationServiceImpl implements ReservationService {

    private static final Map<CarType, Integer> FLEET = Map.of(
            CarType.SEDAN, 3,
            CarType.SUV, 2,
            CarType.VAN, 1
    );

    private final ReservationRepository repository;

    private final Map<CarType, Object> locks = Map.of(
            CarType.SEDAN, new Object(),
            CarType.SUV, new Object(),
            CarType.VAN, new Object()
    );

    public ReservationServiceImpl(ReservationRepository repository) {
        this.repository = repository;
    }

    @Override
    public Reservation reserve(CarType carType, LocalDateTime startDateTime, int numberOfDays) {
        Objects.requireNonNull(carType, "carType is required");
        Objects.requireNonNull(startDateTime, "startDateTime is required");
        if (numberOfDays <= 0) {
            throw new IllegalArgumentException("numberOfDays must be positive");
        }

        LocalDateTime endDateTime = startDateTime.plusDays(numberOfDays);

        synchronized (locks.get(carType)) {
            long booked = repository.findByCarType(carType).stream()
                    .filter(r -> r.overlapsWith(startDateTime, endDateTime))
                    .count();

            if (booked >= FLEET.get(carType)) {
                throw new CarUnavailableException(
                        "No %s available from %s to %s".formatted(carType, startDateTime, endDateTime));
            }

            return repository.save(new Reservation(carType, startDateTime, numberOfDays));
        }
    }

    @Override
    public void cancel(String reservationId) {
        Objects.requireNonNull(reservationId, "reservationId is required");
        boolean removed = repository.deleteById(reservationId);
        if (!removed) {
            throw new NoSuchElementException("Reservation not found: " + reservationId);
        }
    }

    @Override
    public List<Reservation> getReservations(CarType carType) {
        Objects.requireNonNull(carType, "carType is required");
        return repository.findByCarType(carType);
    }
}
