package com.parking.service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.function.LongSupplier;

public final class VirtualClock {
    public static final LocalDateTime START = LocalDateTime.of(2027, 1, 1, 8, 0, 0);
    private static final long NANOS_PER_SECOND = 1_000_000_000L;
    private static final long SPEED = 60L;

    private final LongSupplier nanoTimeSource;
    private final long realStartNanos;

    public VirtualClock() {
        this(System::nanoTime);
    }

    public VirtualClock(LongSupplier nanoTimeSource) {
        this.nanoTimeSource = Objects.requireNonNull(nanoTimeSource, "nanoTimeSource");
        this.realStartNanos = nanoTimeSource.getAsLong();
    }

    public LocalDateTime now() {
        long elapsedNanos = nanoTimeSource.getAsLong() - realStartNanos;
        if (elapsedNanos < 0) {
            elapsedNanos = 0;
        }

        long realWholeSeconds = elapsedNanos / NANOS_PER_SECOND;
        long realRemainderNanos = elapsedNanos % NANOS_PER_SECOND;

        long virtualWholeSeconds = Math.multiplyExact(realWholeSeconds, SPEED);
        long scaledRemainderNanos = realRemainderNanos * SPEED;
        long additionalSeconds = scaledRemainderNanos / NANOS_PER_SECOND;
        long virtualRemainderNanos = scaledRemainderNanos % NANOS_PER_SECOND;

        return START
                .plusSeconds(virtualWholeSeconds + additionalSeconds)
                .plusNanos(virtualRemainderNanos);
    }
}
