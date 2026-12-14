package com.example.fantasygame.api.module.hero.infrastructure.web;

import java.util.Locale;
import java.util.Map;

/** An item as shown to clients: a stable id ({@code chain-mail}) and its name in French. */
public record ItemResponse(String id, String name) {

    /** Names from the subject (weapons and armors tables). */
    private static final Map<String, String> NAMES = Map.of(
            "LONGSWORD", "Épée longue",
            "AXE", "Hache",
            "MACE", "Masse",
            "DAGGER", "Dague",
            "BOW", "Arc",
            "STAFF", "Bâton",
            "LEATHER", "Armure de cuir",
            "CHAIN_MAIL", "Armure de mailles");

    /** @param code item code of the domain ({@code CHAIN_MAIL}); {@code null} gives {@code null} */
    public static ItemResponse of(String code) {
        if (code == null) {
            return null;
        }
        String name = NAMES.get(code);
        if (name == null) {
            throw new IllegalStateException("No name for item " + code);
        }
        return new ItemResponse(code.toLowerCase(Locale.ROOT).replace('_', '-'), name);
    }
}
