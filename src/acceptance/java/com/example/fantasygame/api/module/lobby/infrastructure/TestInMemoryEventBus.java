package com.example.fantasygame.api.module.lobby.infrastructure;

import com.example.fantasygame.api.shared.InMemoryEventBus;
import com.example.fantasygame.api.shared.contracts.IntegrationEvent;

import java.util.ArrayList;
import java.util.List;

public class TestInMemoryEventBus extends InMemoryEventBus {
    private final List<IntegrationEvent> publishedEvents = new ArrayList<>();

    @Override
    public <T extends IntegrationEvent> void publish(T event) {
        publishedEvents.add(event);
        super.publish(event);
    }

    public int count() {
        return publishedEvents.size();
    }

    public void clear() {
        publishedEvents.clear();
    }

    public IntegrationEvent getLastEvent() {
        return publishedEvents.getLast();
    }
}
