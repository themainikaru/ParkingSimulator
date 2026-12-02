package com.parking.service;

import java.io.IOException;

public interface EventLog extends AutoCloseable {
    void append(String line);

    @Override
    void close() throws IOException;
}
