package com.parking.ui;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import java.time.format.DateTimeFormatter;

public final class Formatters {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private Formatters() {
    }

    public static String dateTime(LocalDateTime value) {
        return DATE_TIME.format(value);
    }

    public static String money(long rubles) {
        return String.format(Locale.ROOT, "%,d ₽", rubles).replace(',', ' ');
    }

    public static String duration(Duration duration) {
        long seconds = Math.max(0L, duration.getSeconds());
        long days = seconds / 86_400L;
        long hours = (seconds % 86_400L) / 3_600L;
        long minutes = (seconds % 3_600L) / 60L;
        long remainingSeconds = seconds % 60L;
        if (days > 0) {
            return String.format(Locale.ROOT, "%d дн. %02d:%02d:%02d", days, hours, minutes, remainingSeconds);
        }
        return String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, remainingSeconds);
    }
}
