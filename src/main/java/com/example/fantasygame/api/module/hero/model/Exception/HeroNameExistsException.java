package com.example.fantasygame.api.module.hero.model.Exception;

import com.example.fantasygame.api.module.lobby.model.Error.LobbyNotFoundException;

import java.util.Objects;

public class HeroNameExistsException extends HeroValidationException{
   private final String heroName;

    public HeroNameExistsException(String heroName) {
            super("Hero  " + heroName + " already exists");
            this.heroName = Objects.requireNonNull(heroName, "HeroName is required");
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof HeroNameExistsException that)) return false;
            return Objects.equals(heroName, that.heroName)
                    && Objects.equals(getMessage(), that.getMessage());
        }

        @Override
        public int hashCode() {
            return Objects.hash(heroName, getMessage());
        }
    }