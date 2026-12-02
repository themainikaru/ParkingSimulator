package com.parking.model;

import java.time.LocalDateTime;
import java.util.Objects;

public record ParkingSession(Vehicle vehicle, int slotNumber, LocalDateTime entryTime) {
    public ParkingSession {
        Objects.requireNonNull(vehicle, "vehicle");
        Objects.requireNonNull(entryTime, "entryTime");
        if (slotNumber < 1 || slotNumber > 20) {
            throw new IllegalArgumentException("Номер парковочного места должен быть от 1 до 20");
        }
    }
}
