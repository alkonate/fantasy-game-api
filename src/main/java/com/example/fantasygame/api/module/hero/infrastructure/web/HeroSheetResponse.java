package com.example.fantasygame.api.module.hero.infrastructure.web;

import com.example.fantasygame.api.module.hero.application.HeroProfileSheet;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** The hero sheet returned by {@code POST /heroes}. */
public record HeroSheetResponse(
        UUID id,
        UUID playerId,
        String name,
        String species,
        String heroClass,
        int level,
        int experience,
        Map<String, AbilityResponse> abilities,
        HitPointsResponse hitPoints,
        ItemResponse weapon,
        ItemResponse armor,
        List<ItemResponse> inventory
) {

    public record AbilityResponse(int score, int modifier) {
    }

    /** A hero profile is outside any game: its current hit points are its maximum. */
    public record HitPointsResponse(int current, int max) {
    }

    public static HeroSheetResponse of(HeroProfileSheet sheet) {
        Map<String, AbilityResponse> abilities = new LinkedHashMap<>();
        sheet.abilities().forEach((code, ability) ->
                abilities.put(code.toLowerCase(Locale.ROOT), new AbilityResponse(ability.score(), ability.modifier())));
        return new HeroSheetResponse(
                sheet.id(),
                sheet.playerId(),
                sheet.name(),
                sheet.species(),
                sheet.heroClass(),
                sheet.level(),
                sheet.experience(),
                abilities,
                new HitPointsResponse(sheet.maxHitPoints(), sheet.maxHitPoints()),
                ItemResponse.of(sheet.weapon()),
                ItemResponse.of(sheet.armor()),
                sheet.inventory().stream().map(ItemResponse::of).toList());
    }
}
