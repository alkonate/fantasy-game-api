package com.example.fantasygame.api.shared;

import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SharedConfiguration {

    @Bean
    public IntegrationEventBus integrationEventBus() {
        return new InMemoryEventBus();
    }
}
