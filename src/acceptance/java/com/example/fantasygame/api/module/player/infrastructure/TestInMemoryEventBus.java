package com.example.fantasygame.api.module.player.infrastructure;

import com.example.fantasygame.api.shared.contracts.IntegrationEvent;
import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TestInMemoryEventBus implements IntegrationEventBus {

    private final List<IntegrationEvent<?>> publishedEvents = new ArrayList<>();

    @Override
    public <T extends IntegrationEvent<?>> void publish(T event) {
        Objects.requireNonNull(event, "event must not be null");
        publishedEvents.add(event);
    }

    public <T extends IntegrationEvent<?>> Optional<T> getLastEventAs(Class<T> eventType) {
        Objects.requireNonNull(eventType, "eventType must not be null");
        if (publishedEvents.isEmpty()) {
            return Optional.empty();
        }
        IntegrationEvent<?> last = publishedEvents.get(publishedEvents.size() - 1);
        if (!eventType.isInstance(last)) {
            return Optional.empty();
        }
        return Optional.of(eventType.cast(last));
    }

    public void clear() {
        publishedEvents.clear();
    }

    public int count() {
        return publishedEvents.size();
    }
}