package com.example.fantasygame.api.module.lobby.infrastructure;

import com.example.fantasygame.api.module.lobby.application.LobbyService;
import com.example.fantasygame.api.module.lobby.model.LobbyRepository;
import com.example.fantasygame.api.module.hero.model.HeroRepository;
import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the lobby context: the domain and the service stay free of Spring annotations. */
@Configuration
public class LobbyConfiguration {

    @Bean
    public LobbyRepository lobbyRepository() {
        return new InMemoryLobbyRepository();
    }

    @Bean
    public LobbyService lobbyService(LobbyRepository lobbyRepository, IntegrationEventBus bus, HeroRepository heroRepository) {
        return new LobbyService(lobbyRepository, bus, new MatchServiceGateway(), new HeroProfileGateway(heroRepository));
    }
}
