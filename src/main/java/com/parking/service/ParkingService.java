package com.parking.service;

import com.parking.model.ExitReceipt;
import com.parking.model.ParkingSession;
import com.parking.model.Vehicle;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

public final class ParkingService implements AutoCloseable {
    public static final int CAPACITY = 20;
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final VirtualClock clock;
    private final EventLog log;
    private final PlateGenerator plateGenerator;
    private final Map<Integer, ParkingSession> occupied = new TreeMap<>();

    private LocalDate currentStatsDate;
    private int dailyEntries;
    private int dailyExits;
    private long dailyRevenue;
    private long totalRevenue;
    private int nextColorIndex;
    private boolean closed;

    public ParkingService(VirtualClock clock, EventLog log) {
        this(clock, log, new PlateGenerator());
    }

    public ParkingService(VirtualClock clock, EventLog log, PlateGenerator plateGenerator) {
        this.clock = clock;
        this.log = log;
        this.plateGenerator = plateGenerator;
        this.currentStatsDate = clock.now().toLocalDate();
    }

    public Vehicle createVehicle() {
        ensureOpen();
        return new Vehicle(UUID.randomUUID(), plateGenerator.next(), nextColorIndex++ % 8);
    }

    public boolean enter(Vehicle vehicle, int slotNumber) {
        ensureOpen();
        LocalDateTime now = clock.now();
        rollDaysTo(now.toLocalDate());
        validateSlot(slotNumber);
        if (occupied.containsKey(slotNumber)) {
            return false;
        }

        ParkingSession session = new ParkingSession(vehicle, slotNumber, now);
        occupied.put(slotNumber, session);
        dailyEntries++;
        log.append(format(now) + " - " + vehicle.plate() + " заехал на место " + slotNumber);
        return true;
    }

    public Optional<ExitReceipt> exit(int slotNumber) {
        ensureOpen();
        validateSlot(slotNumber);
        LocalDateTime now = clock.now();
        rollDaysTo(now.toLocalDate());
        ParkingSession session = occupied.remove(slotNumber);
        if (session == null) {
            return Optional.empty();
        }

        Duration duration = Duration.between(session.entryTime(), now);
        long amount = TariffCalculator.calculate(duration);
        ExitReceipt receipt = new ExitReceipt(session, now, duration, amount);
        dailyExits++;
        dailyRevenue += amount;
        totalRevenue += amount;

        String line = format(now) + " - " + session.vehicle().plate()
                + " выехал с места " + slotNumber
                + ". Въезд: " + format(session.entryTime())
                + ". Оплачено: " + amount + "₽";
        log.append(line);
        return Optional.of(receipt);
    }

    public void refreshTime() {
        ensureOpen();
        rollDaysTo(clock.now().toLocalDate());
    }

    private void rollDaysTo(LocalDate targetDate) {
        while (currentStatsDate.isBefore(targetDate)) {
            LocalDateTime summaryTime = currentStatsDate.atTime(23, 59, 59);
            log.append(format(summaryTime) + " - ИТОГ ДНЯ: въехало " + dailyEntries
                    + ", выехало " + dailyExits + ". Выручка: " + dailyRevenue + "₽");
            currentStatsDate = currentStatsDate.plusDays(1);
            dailyEntries = 0;
            dailyExits = 0;
            dailyRevenue = 0L;
        }
    }

    public Optional<ParkingSession> sessionAt(int slotNumber) {
        validateSlot(slotNumber);
        return Optional.ofNullable(occupied.get(slotNumber));
    }

    public List<ParkingSession> sessions() {
        return Collections.unmodifiableList(new ArrayList<>(occupied.values()));
    }

    public int occupiedCount() {
        return occupied.size();
    }

    public int freeCount() {
        return CAPACITY - occupied.size();
    }

    public long dailyRevenue() {
        refreshTime();
        return dailyRevenue;
    }

    public long totalRevenue() {
        return totalRevenue;
    }

    public int dailyEntries() {
        refreshTime();
        return dailyEntries;
    }

    public int dailyExits() {
        refreshTime();
        return dailyExits;
    }

    public LocalDateTime now() {
        return clock.now();
    }

    public long currentPrice(int slotNumber) {
        ParkingSession session = occupied.get(slotNumber);
        if (session == null) {
            return 0L;
        }
        return TariffCalculator.calculate(Duration.between(session.entryTime(), clock.now()));
    }

    public void validateSlot(int slotNumber) {
        if (slotNumber < 1 || slotNumber > CAPACITY) {
            throw new IllegalArgumentException("Место должно иметь номер от 1 до " + CAPACITY);
        }
    }

    private static String format(LocalDateTime value) {
        return DATE_TIME.format(value);
    }

    private void ensureOpen() {
        if (closed) {
            throw new IllegalStateException("Сервис парковки уже закрыт");
        }
    }

    @Override
    public void close() throws IOException {
        if (closed) {
            return;
        }
        LocalDateTime now = clock.now();
        rollDaysTo(now.toLocalDate());
        log.append(format(now) + " - ПРОМЕЖУТОЧНЫЙ ИТОГ ДНЯ"
                + ": въехало " + dailyEntries + ", выехало " + dailyExits
                + ". Выручка: " + dailyRevenue + "₽");
        closed = true;
        log.close();
    }
}
