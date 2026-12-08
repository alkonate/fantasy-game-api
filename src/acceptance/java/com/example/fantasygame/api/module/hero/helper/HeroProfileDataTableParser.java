package com.example.fantasygame.api.module.hero.helper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class HeroProfileDataTableParser {
    private HeroProfileDataTableParser() {
    }

    public static String requireField(Map<String, String> row, String key) {
        String value = row.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing or blank DataTable field: " + key);
        }
        return value.trim();
    }

    public static UUID parseOptionalPlayerId(Map<String, String> row) {
        String rawPlayer = row.get("player");
        if (rawPlayer == null || rawPlayer.isBlank()) {
            return UUID.randomUUID();
        }
        return UUID.fromString(rawPlayer.trim());
    }

    public static Map<String, Integer> parseAbilitiesMap(String raw) {
        Map<String, Integer> abilities = new LinkedHashMap<>();
        for (String entry : raw.split(",")) {
            String[] tokens = entry.trim().split("\\s+");
            if (tokens.length != 2) {
                throw new IllegalArgumentException("Invalid ability entry: " + entry);
            }
            String abilityName = tokens[0].trim();
            int score = Integer.parseInt(tokens[1].trim());
            abilities.put(abilityName, score);
        }
        return Map.copyOf(abilities);
    }
}