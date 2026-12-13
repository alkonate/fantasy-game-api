package com.example.fantasygame.api.module.lobby.infrastructure;

import com.example.fantasygame.api.module.hero.infrastructure.InMemoryHeroProfileRepository;
import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.module.hero.model.valueobject.*;
import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HeroProfileGatewayTest {

    private final InMemoryHeroProfileRepository heroRepository = new InMemoryHeroProfileRepository();
    private final HeroProfileGateway gateway = new HeroProfileGateway(heroRepository);

    private HeroProfile savedHeroOf(PlayerId owner) {
        Map<AbilityType, Integer> abilities = new EnumMap<>(AbilityType.class);
        for (AbilityType type : AbilityType.values()) abilities.put(type, 10);
        return heroRepository.save(HeroProfile.create(
                new com.example.fantasygame.api.module.hero.model.valueobject.PlayerId(owner.value()),
                new Name("Thorin"), HeroSpecies.DWARF, HeroClass.WARRIOR,
                Abilities.chosen(abilities), Instant.parse("2026-01-01T10:00:00Z")));
    }

    @Test
    void shouldBeOwned_whenHeroBelongsToPlayer() {
        PlayerId owner = PlayerId.generate();
        HeroProfile hero = savedHeroOf(owner);

        assertTrue(gateway.isOwnedBy(new HeroId(hero.id().value()), owner));
    }

    @Test
    void shouldNotBeOwned_whenHeroBelongsToAnotherPlayer() {
        HeroProfile hero = savedHeroOf(PlayerId.generate());

        assertFalse(gateway.isOwnedBy(new HeroId(hero.id().value()), PlayerId.generate()));
    }

    @Test
    void shouldNotBeOwned_whenHeroDoesNotExist() {
        assertFalse(gateway.isOwnedBy(HeroId.generate(), PlayerId.generate()));
    }
}
