package com.example.fantasygame.api.module.hero.infrastructure;

import com.example.fantasygame.api.module.hero.application.HeroProfileService;
import com.example.fantasygame.api.module.hero.model.HeroRepository;
import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Wires the hero context: the domain and the service stay free of Spring annotations. */
@Configuration
public class HeroConfiguration {

    @Bean
    public HeroRepository heroRepository() {
        return new InMemoryHeroProfileRepository();
    }

    @Bean
    public HeroProfileService heroProfileService(HeroRepository heroRepository, IntegrationEventBus bus) {
        return new HeroProfileService(heroRepository, bus, Clock.systemUTC());
    }
}
