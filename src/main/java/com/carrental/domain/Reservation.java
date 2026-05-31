package com.carrental.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class Reservation {

    private final UUID id;
    private final CarType carType;
    private final LocalDateTime startDateTime;
    private final int numberOfDays;

    public Reservation(CarType carType, LocalDateTime startDateTime, int numberOfDays) {
        this.id = UUID.randomUUID();
        this.carType = carType;
        this.startDateTime = startDateTime;
        this.numberOfDays = numberOfDays;
    }

    public UUID getId() {
        return id;
    }

    public CarType getCarType() {
        return carType;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public int getNumberOfDays() {
        return numberOfDays;
    }

    public LocalDateTime getEndDateTime() {
        return startDateTime.plusDays(numberOfDays);
    }

    public boolean overlapsWith(LocalDateTime start, LocalDateTime end) {
        return startDateTime.isBefore(end) && getEndDateTime().isAfter(start);
    }
}
