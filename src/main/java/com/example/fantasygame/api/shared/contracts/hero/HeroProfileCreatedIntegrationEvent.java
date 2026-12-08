package com.example.fantasygame.api.shared.contracts.hero;

import com.example.fantasygame.api.shared.contracts.IntegrationEvent;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record HeroProfileCreatedIntegrationEvent(
        UUID eventId,
        Instant occurredOn,
        String eventType,
        Payload payload
) implements IntegrationEvent<HeroProfileCreatedIntegrationEvent.Payload> {

    public static final String EVENT_TYPE = "HeroProfileCreated";

    public HeroProfileCreatedIntegrationEvent {
        Objects.requireNonNull(eventId, "eventId must not be null");
        Objects.requireNonNull(occurredOn, "occurredOn must not be null");
        Objects.requireNonNull(eventType, "eventType must not be null");
        Objects.requireNonNull(payload, "payload must not be null");
    }

    public static HeroProfileCreatedIntegrationEvent of(UUID heroId, UUID playerId, String name) {
        return new HeroProfileCreatedIntegrationEvent(
                UUID.randomUUID(),
                Instant.now(),
                EVENT_TYPE,
                new Payload(heroId, playerId, name)
        );
    }

    public record Payload(UUID heroProfilId, UUID playerId, String name) {
        public Payload {
            Objects.requireNonNull(heroProfilId, "heroProfilId must not be null");
            Objects.requireNonNull(playerId, "playerId must not be null");
            Objects.requireNonNull(name, "name must not be null");
            if (name.isBlank()) {
                throw new IllegalArgumentException("name must not be blank");
            }
        }
    }
}