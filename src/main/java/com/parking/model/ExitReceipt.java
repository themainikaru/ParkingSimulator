package com.parking.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public record ExitReceipt(
        ParkingSession session,
        LocalDateTime exitTime,
        Duration duration,
        long amountRubles) {

    public ExitReceipt {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(exitTime, "exitTime");
        Objects.requireNonNull(duration, "duration");
        if (duration.isNegative() || amountRubles < 0) {
            throw new IllegalArgumentException("Длительность и сумма не могут быть отрицательными");
        }
    }
}
