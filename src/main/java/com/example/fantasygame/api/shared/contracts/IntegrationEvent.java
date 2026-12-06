package com.example.fantasygame.api.shared.contracts;

import java.time.Instant;
import java.util.UUID;

public interface IntegrationEvent<T> {
    UUID eventId();
    Instant occurredOn();
    String eventType();
    T payload();
}
