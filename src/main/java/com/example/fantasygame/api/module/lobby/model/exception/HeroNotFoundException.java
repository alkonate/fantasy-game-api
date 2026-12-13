package com.example.fantasygame.api.module.lobby.model.exception;

import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;
import lombok.Getter;

import java.util.Objects;

/** The hero does not exist or is not owned by the player (both refused the same way). */
public class HeroNotFoundException extends RuntimeException {
    @Getter
    private final HeroId heroId;

    public HeroNotFoundException(HeroId heroId) {
        super("Hero " + Objects.requireNonNull(heroId, "Hero id is required").value() + " not found");
        this.heroId = heroId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HeroNotFoundException that)) return false;
        return Objects.equals(heroId, that.heroId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(heroId);
    }
}
