package com.example.fantasygame.api.module.lobby.infrastructure;

import com.example.fantasygame.api.module.hero.model.HeroRepository;
import com.example.fantasygame.api.module.lobby.application.HeroGateway;
import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;

import java.util.Objects;

/** Asks the hero context whether a hero profile belongs to a player. */
public class HeroProfileGateway implements HeroGateway {
    private final HeroRepository heroRepository;

    public HeroProfileGateway(HeroRepository heroRepository) {
        this.heroRepository = Objects.requireNonNull(heroRepository, "heroRepository must not be null");
    }

    @Override
    public boolean isOwnedBy(HeroId heroId, PlayerId playerId) {
        var owner = new com.example.fantasygame.api.module.hero.model.valueobject.PlayerId(playerId.value());
        return heroRepository.findByPlayerId(owner).stream()
                .anyMatch(profile -> profile.id().value().equals(heroId.value()));
    }
}
