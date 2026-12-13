package com.example.fantasygame.api.module.hero.helper;

import com.example.fantasygame.api.module.hero.application.HeroProfileSummary;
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

    /** Compares the list in order, on the columns given in the DataTable only. */
    public static void assertSummaries(List<Map<String, String>> expectedRows, List<HeroProfileSummary> actual) {
        List<String> columns = expectedRows.isEmpty() ? List.of() : List.copyOf(expectedRows.get(0).keySet());
        List<Map<String, String>> expected = expectedRows.stream()
                .map(row -> columns.stream().collect(Collectors.toMap(c -> c, c -> row.get(c).trim())))
                .toList();
        List<Map<String, String>> actualRows = actual.stream()
                .map(summary -> columns.stream().collect(Collectors.toMap(c -> c, c -> summaryField(summary, c))))
                .toList();
        assertEquals(expected, actualRows, "Unexpected hero profile list");
    }

    private static String summaryField(HeroProfileSummary summary, String key) {
        return switch (key) {
            case "name" -> summary.name();
            case "species" -> summary.species();
            case "heroClass" -> summary.heroClass();
            case "level" -> String.valueOf(summary.level());
            default -> throw new IllegalArgumentException("Unknown hero profile summary field: " + key);
        };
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
