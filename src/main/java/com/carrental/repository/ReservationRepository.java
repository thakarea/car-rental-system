package com.carrental.repository;

import com.carrental.domain.CarType;
import com.carrental.domain.Reservation;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository {
    Reservation save(Reservation reservation);

    Optional<Reservation> findById(String id);

    List<Reservation> findByCarType(CarType carType);

    boolean deleteById(String id);
}
