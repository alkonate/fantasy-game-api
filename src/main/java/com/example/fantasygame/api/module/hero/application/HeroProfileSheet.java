package com.example.fantasygame.api.module.hero.application;

import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.module.hero.model.valueobject.Ability;
import com.example.fantasygame.api.module.hero.model.valueobject.AbilityType;
import com.example.fantasygame.api.module.hero.model.valueobject.Item;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Read model of a whole hero profile. Codes of the domain only (e.g. {@code STRENGTH}, {@code LONGSWORD}):
 * the web layer turns them into its own representation.
 *
 * @param abilities final scores (species bonus applied) with their modifier, in the order of {@link AbilityType}
 * @param armor     equipped armor code, {@code null} when the hero wears none
 */
public record HeroProfileSheet(
        UUID id,
        UUID playerId,
        String name,
        String species,
        String heroClass,
        int level,
        int experience,
        Map<String, AbilityScore> abilities,
        int maxHitPoints,
        String weapon,
        String armor,
        List<String> inventory
) {

    public HeroProfileSheet {
        abilities = Collections.unmodifiableMap(new LinkedHashMap<>(abilities));
        inventory = List.copyOf(inventory);
    }

    public record AbilityScore(int score, int modifier) {
    }

    public static HeroProfileSheet of(HeroProfile profile) {
        Objects.requireNonNull(profile, "profile must not be null");
        Map<String, AbilityScore> abilities = new LinkedHashMap<>();
        for (AbilityType type : AbilityType.values()) {
            Ability ability = profile.abilities().get(type);
            abilities.put(type.name(), new AbilityScore(ability.score(), ability.modifier()));
        }
        return new HeroProfileSheet(
                profile.id().value(),
                profile.playerId().value(),
                profile.name().value(),
                profile.species().name(),
                profile.heroClass().name(),
                profile.experience().level(),
                profile.experience().xp(),
                abilities,
                profile.maxHitPoints().value(),
                profile.equippedWeapon().name(),
                profile.equippedArmor().map(Enum::name).orElse(null),
                profile.inventory().items().stream().map(Item::name).toList());
    }
}
