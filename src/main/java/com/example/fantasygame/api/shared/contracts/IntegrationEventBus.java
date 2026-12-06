package com.example.fantasygame.api.shared.contracts;

public interface IntegrationEventBus {
        <T extends IntegrationEvent<?>> void publish(T event);
}
