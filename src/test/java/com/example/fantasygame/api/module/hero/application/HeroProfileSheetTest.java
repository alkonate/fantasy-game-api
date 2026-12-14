package com.example.fantasygame.api.module.hero.application;

import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.module.hero.model.valueobject.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HeroProfileSheetTest {

    private static HeroProfile hero(HeroSpecies species, HeroClass heroClass) {
        Map<AbilityType, Integer> chosen = new EnumMap<>(AbilityType.class);
        for (AbilityType type : AbilityType.values()) chosen.put(type, 10);
        chosen.put(AbilityType.STRENGTH, 15);
        return HeroProfile.create(PlayerId.generate(), new Name("Thorin"), species, heroClass,
                Abilities.chosen(chosen), Instant.parse("2026-01-01T10:00:00Z"));
    }

    @Test
    void shouldShowFinalScoresWithTheirModifier_whenSpeciesGivesABonus() {
        HeroProfileSheet sheet = HeroProfileSheet.of(hero(HeroSpecies.DWARF, HeroClass.WARRIOR));

        assertEquals(new HeroProfileSheet.AbilityScore(16, 3), sheet.abilities().get("STRENGTH"));
        assertEquals(new HeroProfileSheet.AbilityScore(12, 1), sheet.abilities().get("CONSTITUTION"));
        assertEquals(List.of("STRENGTH", "DEXTERITY", "CONSTITUTION", "INTELLIGENCE", "WISDOM", "CHARISMA"),
                List.copyOf(sheet.abilities().keySet()));
    }

    @Test
    void shouldShowTheIdentityAndProgression_whenHeroIsNew() {
        HeroProfile hero = hero(HeroSpecies.DWARF, HeroClass.WARRIOR);

        HeroProfileSheet sheet = HeroProfileSheet.of(hero);

        assertEquals(hero.id().value(), sheet.id());
        assertEquals(hero.playerId().value(), sheet.playerId());
        assertEquals("Thorin", sheet.name());
        assertEquals("DWARF", sheet.species());
        assertEquals("WARRIOR", sheet.heroClass());
        assertEquals(1, sheet.level());
        assertEquals(0, sheet.experience());
        assertEquals(hero.maxHitPoints().value(), sheet.maxHitPoints());
    }

    @Test
    void shouldShowTheEquippedAndCarriedItems_whenClassHasAWeaponAndAnArmor() {
        HeroProfileSheet sheet = HeroProfileSheet.of(hero(HeroSpecies.DWARF, HeroClass.WARRIOR));

        assertEquals("LONGSWORD", sheet.weapon());
        assertEquals("CHAIN_MAIL", sheet.armor());
        assertEquals(List.of("LONGSWORD", "CHAIN_MAIL"), sheet.inventory());
    }

    @Test
    void shouldHaveNoArmor_whenClassStartsWithoutArmor() {
        assertNull(HeroProfileSheet.of(hero(HeroSpecies.HUMAN, HeroClass.MAGE)).armor());
    }
}
