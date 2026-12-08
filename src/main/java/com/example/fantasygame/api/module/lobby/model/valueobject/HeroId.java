package com.example.fantasygame.api.module.lobby.model.valueobject;

import java.util.Objects;
import java.util.UUID;

public record HeroId(UUID value) {
    public HeroId {
        Objects.requireNonNull(value, "HeroId value is required");
    }

    public static HeroId generate() { return new HeroId(UUID.randomUUID()); }
}
