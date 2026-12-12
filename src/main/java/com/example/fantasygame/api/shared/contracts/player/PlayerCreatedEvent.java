package com.example.fantasygame.api.shared.contracts.player;

import com.example.fantasygame.api.shared.contracts.IntegrationEvent;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record PlayerCreatedEvent(
        UUID eventId,
        Instant occurredOn,
        String eventType,
        Payload payload
) implements IntegrationEvent<PlayerCreatedEvent.Payload> {

    public static final String EVENT_TYPE = "PlayerCreated";

    public PlayerCreatedEvent {
        Objects.requireNonNull(eventId, "eventId must not be null");
        Objects.requireNonNull(occurredOn, "occurredOn must not be null");
        Objects.requireNonNull(eventType, "eventType must not be null");
        Objects.requireNonNull(payload, "payload must not be null");
    }

    public static PlayerCreatedEvent of(UUID playerId) {
        return new PlayerCreatedEvent(
                UUID.randomUUID(),
                Instant.now(),
                EVENT_TYPE,
                new Payload(playerId)
        );
    }

    public record Payload(UUID playerId) {
        public Payload {
            Objects.requireNonNull(playerId, "playerId must not be null");
        }
    }
}