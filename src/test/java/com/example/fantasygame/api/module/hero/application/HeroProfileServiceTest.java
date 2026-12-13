package com.example.fantasygame.api.module.hero.application;

import com.example.fantasygame.api.module.hero.infrastructure.InMemoryHeroProfileRepository;
import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.module.hero.model.valueobject.*;
import com.example.fantasygame.api.shared.InMemoryEventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Detail rules of the hero creation use case. The nominal case and the refusals of the feature are
 * covered by the acceptance tests (creation_hero_profile.feature).
 */
class HeroProfileServiceTest {

    private static final Map<String, Integer> ABILITIES = Map.of(
            "STRENGTH", 10, "DEXTERITY", 10, "CONSTITUTION", 10,
            "INTELLIGENCE", 10, "WISDOM", 10, "CHARISMA", 10);

    private InMemoryHeroProfileRepository repository;
    private HeroProfileService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryHeroProfileRepository();
        service = new HeroProfileService(repository, new InMemoryEventBus());
    }

    private HeroProfileId create(String name) {
        return service.create(new CreateHeroProfileCommand(UUID.randomUUID(), name, "HUMAN", "WARRIOR", ABILITIES));
    }

    @Test
    void shouldTrimName_whenNameHasSurroundingSpaces() {
        create("  Jean Pierre ");

        HeroProfile saved = repository.findByName(new Name("Jean Pierre")).orElseThrow();
        assertEquals("Jean Pierre", saved.name().value());
    }
}
