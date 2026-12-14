package com.example.fantasygame.api.module.hero.infrastructure.web;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Body of {@code POST /heroes}. Ability keys are the ones of the hero sheet ({@code strength}...).
 * A missing field or a missing score makes the request malformed (400).
 */
public record CreateHeroRequest(String name, String species, String heroClass, Map<String, Integer> abilities) {
    public CreateHeroRequest {
        Objects.requireNonNull(name, "name is required");
        Objects.requireNonNull(species, "species is required");
        Objects.requireNonNull(heroClass, "heroClass is required");
        Objects.requireNonNull(abilities, "abilities is required");
        abilities.forEach((ability, score) -> Objects.requireNonNull(score, "score of " + ability + " is required"));
    }

    /** Ability names as the domain expects them ({@code STRENGTH}...). */
    public Map<String, Integer> abilitiesByCode() {
        return abilities.entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey().toUpperCase(Locale.ROOT), Map.Entry::getValue));
    }
}
