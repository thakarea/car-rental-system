package com.carrental.service;

import com.carrental.domain.CarType;
import com.carrental.domain.Reservation;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationService {
    Reservation reserve(CarType carType, LocalDateTime startDateTime, int numberOfDays);
    void cancel(String reservationId);
    List<Reservation> getReservations(CarType carType);
}
