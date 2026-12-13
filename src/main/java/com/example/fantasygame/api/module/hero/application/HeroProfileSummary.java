package com.example.fantasygame.api.module.hero.application;

import com.example.fantasygame.api.module.hero.model.HeroProfile;

import java.util.Objects;
import java.util.UUID;

/** Read model of a hero profile in a player's list. */
public record HeroProfileSummary(UUID heroProfileId, String name, String species, String heroClass, int level) {

    public static HeroProfileSummary of(HeroProfile profile) {
        Objects.requireNonNull(profile, "profile must not be null");
        return new HeroProfileSummary(
                profile.id().value(),
                profile.name().value(),
                profile.species().name(),
                profile.heroClass().name(),
                profile.experience().level());
    }
}
