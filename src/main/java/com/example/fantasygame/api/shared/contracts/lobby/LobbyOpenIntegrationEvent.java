package com.example.fantasygame.api.shared.contracts.lobby;

import com.example.fantasygame.api.shared.contracts.IntegrationEvent;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record LobbyOpenIntegrationEvent(
        UUID eventId,
        Instant occurredOn,
        String eventType,
        Payload payload
) implements IntegrationEvent<LobbyOpenIntegrationEvent.Payload> {

    public static final String EVENT_TYPE = "LobbyOpened";

    public LobbyOpenIntegrationEvent {
        Objects.requireNonNull(eventId, "eventId must not be null");
        Objects.requireNonNull(occurredOn, "occurredOn must not be null");
        Objects.requireNonNull(eventType, "eventType must not be null");
        Objects.requireNonNull(payload, "payload must not be null");
    }

    public static LobbyOpenIntegrationEvent of(UUID lobbyId, UUID hostId) {
        return new LobbyOpenIntegrationEvent(
                UUID.randomUUID(),
                Instant.now(),
                EVENT_TYPE,
                new Payload(lobbyId, hostId)
        );
    }

    public record Payload(UUID lobbyId, UUID hostId) {
        public Payload {
            Objects.requireNonNull(lobbyId, "lobbyId must not be null");
            Objects.requireNonNull(hostId, "hostId must not be null");
        }
    }
}