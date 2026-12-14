package com.example.fantasygame.api.module.hero.infrastructure.web;

import com.example.fantasygame.api.module.hero.application.HeroProfileSummary;

import java.util.UUID;

/** A hero in the list returned by {@code GET /heroes}. */
public record HeroListItemResponse(UUID id, String name, String species, String heroClass, int level) {

    public static HeroListItemResponse of(HeroProfileSummary summary) {
        return new HeroListItemResponse(
                summary.heroProfileId(), summary.name(), summary.species(), summary.heroClass(), summary.level());
    }
}
