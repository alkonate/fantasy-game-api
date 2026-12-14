package com.example.fantasygame.api.shared.contracts.lobby;

import com.example.fantasygame.api.shared.contracts.IntegrationEvent;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record LobbyLockedEvent(
        UUID eventId,
        Instant occurredOn,
        String eventType,
        Payload payload
) implements IntegrationEvent<LobbyLockedEvent.Payload> {

    public static final String EVENT_TYPE = "LobbyLocked";

    public LobbyLockedEvent {
        Objects.requireNonNull(eventId, "eventId must not be null");
        Objects.requireNonNull(occurredOn, "occurredOn must not be null");
        Objects.requireNonNull(eventType, "eventType must not be null");
        Objects.requireNonNull(payload, "payload must not be null");
    }

    public static LobbyLockedEvent of(UUID lobbyId) {
        return new LobbyLockedEvent(
                UUID.randomUUID(),
                Instant.now(),
                EVENT_TYPE,
                new Payload(lobbyId)
        );
    }

    public record Payload(UUID lobbyId) {
        public Payload {
            Objects.requireNonNull(lobbyId, "lobbyId must not be null");
        }
    }
}
