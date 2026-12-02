package com.parking.service;

import java.time.Duration;
import java.util.Objects;

public final class TariffCalculator {
    public static final long RATE_RUBLES = 200L;
    public static final Duration FREE_LIMIT = Duration.ofMinutes(20);
    public static final Duration HOURLY_LIMIT = Duration.ofHours(12);
    private static final long SECONDS_PER_HOUR = 60L * 60L;
    private static final long SECONDS_PER_DAY = 24L * SECONDS_PER_HOUR;

    private TariffCalculator() {
    }

    public static long calculate(Duration duration) {
        Objects.requireNonNull(duration, "duration");
        if (duration.isNegative()) {
            throw new IllegalArgumentException("Длительность стоянки не может быть отрицательной");
        }
        if (duration.compareTo(FREE_LIMIT) <= 0) {
            return 0L;
        }
        if (duration.compareTo(HOURLY_LIMIT) <= 0) {
            return RATE_RUBLES * ceilUnits(duration, SECONDS_PER_HOUR);
        }
        return RATE_RUBLES * ceilUnits(duration, SECONDS_PER_DAY);
    }

    private static long ceilUnits(Duration duration, long unitSeconds) {
        long seconds = duration.getSeconds();
        int nanos = duration.getNano();
        long wholeUnits = seconds / unitSeconds;
        boolean hasRemainder = seconds % unitSeconds != 0 || nanos != 0;
        return wholeUnits + (hasRemainder ? 1L : 0L);
    }
}
