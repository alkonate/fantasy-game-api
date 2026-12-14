package com.example.fantasygame.api.module.player.infrastructure;

import com.example.fantasygame.api.module.player.application.PlayerService;
import com.example.fantasygame.api.module.player.model.PasswordHasher;
import com.example.fantasygame.api.module.player.model.PlayerRepository;
import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the player context: the domain and the service stay free of Spring annotations. */
@Configuration
public class PlayerConfiguration {

    @Bean
    public PlayerRepository playerRepository() {
        return new InMemoryPlayerRepository();
    }

    @Bean
    public PasswordHasher passwordHasher() {
        return new BCryptPasswordHasher();
    }

    @Bean
    public PlayerService playerService(PasswordHasher passwordHasher, PlayerRepository playerRepository,
                                       IntegrationEventBus bus) {
        return new PlayerService(passwordHasher, playerRepository, bus);
    }
}
