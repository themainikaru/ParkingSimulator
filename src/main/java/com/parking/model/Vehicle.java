package com.parking.model;

import java.util.Objects;
import java.util.UUID;

public record Vehicle(UUID id, String plate, int colorIndex) {
    public Vehicle {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(plate, "plate");
        if (plate.isBlank()) {
            throw new IllegalArgumentException("Государственный номер не может быть пустым");
        }
    }
}
