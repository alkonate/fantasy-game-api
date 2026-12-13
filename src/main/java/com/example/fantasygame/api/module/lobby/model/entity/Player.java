package com.example.fantasygame.api.module.lobby.model.entity;

import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import lombok.Getter;

import java.util.Objects;
import java.util.Optional;

/** A member of a lobby, with the hero profile they chose (if any). */
public class Player {
    @Getter
    private final PlayerId id;
    private HeroId selectedHero;

    private Player(PlayerId id, HeroId selectedHero) {
        this.id = Objects.requireNonNull(id, "Player id is required");
        this.selectedHero = selectedHero;
    }

    public static Player of(PlayerId playerId) {
        return new Player(playerId, null);
    }

    /** Rebuilds a stored member who already chose a hero. */
    public static Player withHero(PlayerId playerId, HeroId heroId) {
        return new Player(playerId, Objects.requireNonNull(heroId, "Hero id is required"));
    }

    public Optional<HeroId> getSelectedHero() {
        return Optional.ofNullable(selectedHero);
    }

    /** A new choice replaces the previous one. Called by the Lobby aggregate only. */
    public void chooseHero(HeroId heroId) {
        this.selectedHero = Objects.requireNonNull(heroId, "Hero id is required");
    }
}
