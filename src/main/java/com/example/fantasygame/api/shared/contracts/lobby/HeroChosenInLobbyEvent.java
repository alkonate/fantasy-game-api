package com.example.fantasygame.api.shared.contracts.lobby;

import com.example.fantasygame.api.shared.contracts.IntegrationEvent;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record HeroChosenInLobbyEvent(
        UUID eventId,
        Instant occurredOn,
        String eventType,
        Payload payload
) implements IntegrationEvent<HeroChosenInLobbyEvent.Payload> {

    public static final String EVENT_TYPE = "HeroChosenInLobby";

    public HeroChosenInLobbyEvent {
        Objects.requireNonNull(eventId, "eventId must not be null");
        Objects.requireNonNull(occurredOn, "occurredOn must not be null");
        Objects.requireNonNull(eventType, "eventType must not be null");
        Objects.requireNonNull(payload, "payload must not be null");
    }

    public static HeroChosenInLobbyEvent of(UUID lobbyId, UUID playerId) {
        return new HeroChosenInLobbyEvent(
                UUID.randomUUID(),
                Instant.now(),
                EVENT_TYPE,
                new Payload(lobbyId, playerId)
        );
    }

    public record Payload(UUID lobbyId, UUID playerId) {
        public Payload {
            Objects.requireNonNull(lobbyId, "lobbyId must not be null");
            Objects.requireNonNull(playerId, "playerId must not be null");
        }
    }
}
