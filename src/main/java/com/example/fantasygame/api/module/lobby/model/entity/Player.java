package com.example.fantasygame.api.module.lobby.model.entity;

import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import lombok.Getter;

import java.util.Optional;

public class Player {
    @Getter
    private final PlayerId id;
    private final Optional<HeroId> heroId;

    private Player(PlayerId id) {
        this.id = id;
        this.heroId = Optional.empty();
    }

    public static Player of(PlayerId playerId) {
        return new Player(playerId);
    }
}
