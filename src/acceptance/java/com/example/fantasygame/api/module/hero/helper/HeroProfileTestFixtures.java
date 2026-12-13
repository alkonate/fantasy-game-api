package com.example.fantasygame.api.module.hero.helper;

import com.example.fantasygame.api.module.hero.application.CreateHeroProfileCommand;
import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.module.hero.model.valueobject.*;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static com.example.fantasygame.api.module.hero.helper.HeroProfileDataTableParser.parseAbilitiesMap;
import static com.example.fantasygame.api.module.hero.helper.HeroProfileDataTableParser.requireField;

public final class HeroProfileTestFixtures {
    private static final String DEFAULT_NAME = "Yal";
    private static final String DEFAULT_SPECIES = "HUMAN";
    private static final String DEFAULT_CLASS = "WARRIOR";
    private static final Instant DEFAULT_CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");
    private static final String DEFAULT_ABILITIES =
            "STRENGTH 4, DEXTERITY 9, CONSTITUTION 4, INTELLIGENCE 12, WISDOM 8, CHARISMA 15";

    private HeroProfileTestFixtures() {
    }

    /** Builds the command from the DataTable; a missing key takes its default value. */
    public static CreateHeroProfileCommand createHeroProfileCommandFrom(Map<String, String> row, UUID playerId) {
        Objects.requireNonNull(playerId);
        Objects.requireNonNull(row);
        return new CreateHeroProfileCommand(
                playerId,
                row.getOrDefault("name", DEFAULT_NAME),
                row.getOrDefault("species", DEFAULT_SPECIES),
                row.getOrDefault("heroClass", DEFAULT_CLASS),
                parseAbilitiesMap(row.getOrDefault("abilities", DEFAULT_ABILITIES))
        );
    }

    public static CreateHeroProfileCommand createHeroProfileCommandWithName(UUID playerId, String name) {
        return createHeroProfileCommandFrom(Map.of("name", name), playerId);
    }

    public static HeroProfile aHeroProfile(String name, PlayerId owner) {
        return HeroProfile.create(
                owner,
                new Name(name),
                HeroSpecies.valueOf(DEFAULT_SPECIES),
                HeroClass.valueOf(DEFAULT_CLASS),
                Abilities.chosenFromNames(parseAbilitiesMap(DEFAULT_ABILITIES)),
                DEFAULT_CREATED_AT
        );
    }

    /** Stored profile built from a DataTable row (name required; species, heroClass, experience, createdAt optional). */
    public static HeroProfile aStoredHeroProfileFrom(Map<String, String> row, PlayerId owner) {
        Objects.requireNonNull(row);
        Objects.requireNonNull(owner);
        Instant createdAt = row.containsKey("createdAt") ? Instant.parse(row.get("createdAt").trim()) : DEFAULT_CREATED_AT;
        HeroProfile created = HeroProfile.create(
                owner,
                new Name(requireField(row, "name")),
                HeroSpecies.valueOf(row.getOrDefault("species", DEFAULT_SPECIES).trim()),
                HeroClass.valueOf(row.getOrDefault("heroClass", DEFAULT_CLASS).trim()),
                Abilities.chosenFromNames(parseAbilitiesMap(DEFAULT_ABILITIES)),
                createdAt
        );
        int xp = Integer.parseInt(row.getOrDefault("experience", "0").trim());
        return HeroProfile.restore(created.id(), created.playerId(), created.name(), created.species(),
                created.heroClass(), created.abilities(), new Experience(xp), created.maxHitPoints(),
                created.equippedWeapon(), created.equippedArmor(), created.inventory(), created.createdAt());
    }
}
