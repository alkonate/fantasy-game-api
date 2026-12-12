package com.example.fantasygame.api.module.player.helper;

import java.util.Map;

public final class PlayerDataTableParser {
    private PlayerDataTableParser() {}

    public static String requireField(Map<String, String> row, String key) {
        String value = row.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing or blank DataTable field: " + key);
        }
        return value.trim();
    }
}
