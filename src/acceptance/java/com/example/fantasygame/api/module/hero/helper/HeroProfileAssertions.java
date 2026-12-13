package com.example.fantasygame.api.module.hero.helper;

import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.module.hero.model.valueobject.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.example.fantasygame.api.module.hero.helper.HeroProfileDataTableParser.parseAbilitiesMap;
import static org.junit.jupiter.api.Assertions.assertEquals;

public final class HeroProfileAssertions {
    private HeroProfileAssertions() {
    }

    /** Checks only the keys given in the DataTable. */
    public static void assertProfileFields(HeroProfile profile, Map<String, String> row) {
        row.forEach((key, raw) -> {
            String value = raw.trim();
            switch (key) {
                case "name" -> assertEquals(value, profile.name().value(), "Unexpected name");
                case "species" -> assertEquals(HeroSpecies.valueOf(value), profile.species(), "Unexpected species");
                case "heroClass" -> assertEquals(HeroClass.valueOf(value), profile.heroClass(), "Unexpected heroClass");
                case "level" -> assertEquals(Integer.parseInt(value), profile.experience().level(), "Unexpected level");
                case "experience" -> assertEquals(Integer.parseInt(value), profile.experience().xp(), "Unexpected experience");
                case "abilities" -> assertEquals(parseAbilitiesMap(value), scores(profile), "Unexpected abilities");
                case "modifiers" -> assertEquals(parseAbilitiesMap(value), modifiers(profile), "Unexpected modifiers");
                case "maxHp" -> assertEquals(Integer.parseInt(value), profile.maxHitPoints().value(), "Unexpected maxHp");
                case "weapon" -> assertEquals(WeaponType.valueOf(value), profile.equippedWeapon(), "Unexpected weapon");
                case "armor" -> assertEquals(Optional.of(ArmorType.valueOf(value)), profile.equippedArmor(), "Unexpected armor");
                case "inventory" -> assertEquals(parseItemNames(value), itemNames(profile), "Unexpected inventory");
                default -> throw new IllegalArgumentException("Unknown hero profile field: " + key);
            }
        });
    }

    private static Map<String, Integer> scores(HeroProfile profile) {
        return profile.abilities().values().stream()
                .collect(Collectors.toMap(a -> a.type().name(), Ability::score));
    }

    private static Map<String, Integer> modifiers(HeroProfile profile) {
        return profile.abilities().values().stream()
                .collect(Collectors.toMap(a -> a.type().name(), Ability::modifier));
    }

    private static List<String> parseItemNames(String raw) {
        return Arrays.stream(raw.split(",")).map(String::trim).sorted().toList();
    }

    private static List<String> itemNames(HeroProfile profile) {
        return profile.inventory().items().stream().map(Item::name).sorted().toList();
    }
}
