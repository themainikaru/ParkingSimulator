package com.parking.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.function.Consumer;

public final class FileEventLog implements EventLog {
    private static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private final BufferedWriter writer;
    private final Path file;
    private final Consumer<String> onLine;
    private boolean closed;

    public FileEventLog(Path directory, Consumer<String> onLine) throws IOException {
        Objects.requireNonNull(directory, "directory");
        this.onLine = onLine == null ? ignored -> { } : onLine;
        Files.createDirectories(directory);

        String stamp = LocalDateTime.now().format(FILE_STAMP);
        Path candidate = directory.resolve("parking-" + stamp + ".txt");
        int suffix = 1;
        while (Files.exists(candidate)) {
            candidate = directory.resolve("parking-" + stamp + "-" + suffix++ + ".txt");
        }
        this.file = candidate;
        this.writer = Files.newBufferedWriter(
                file,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE);
    }

    @Override
    public synchronized void append(String line) {
        if (closed) {
            throw new IllegalStateException("Журнал уже закрыт");
        }
        try {
            writer.write(line);
            writer.newLine();
            writer.flush();
            onLine.accept(line);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось записать событие в журнал " + file, exception);
        }
    }

    public Path file() {
        return file;
    }

    @Override
    public synchronized void close() throws IOException {
        if (!closed) {
            writer.flush();
            writer.close();
            closed = true;
        }
    }
}
