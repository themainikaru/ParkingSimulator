package com.parking.service;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class PlateGenerator {
    private static final char[] LETTERS = "АВЕКМНОРСТУХ".toCharArray();
    private static final int COMBINATIONS = LETTERS.length * 999 * LETTERS.length * LETTERS.length;
    private final Set<String> used = new HashSet<>();

    public synchronized String next() {
        if (used.size() >= COMBINATIONS) {
            throw new IllegalStateException("Исчерпано пространство уникальных автомобильных номеров");
        }
        while (true) {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            char first = LETTERS[random.nextInt(LETTERS.length)];
            int digits = random.nextInt(1, 1000);
            char second = LETTERS[random.nextInt(LETTERS.length)];
            char third = LETTERS[random.nextInt(LETTERS.length)];
            String plate = String.format(Locale.ROOT, "%c%03d%c%c", first, digits, second, third);
            if (used.add(plate)) {
                return plate;
            }
        }
    }

    public synchronized int generatedCount() {
        return used.size();
    }
}
