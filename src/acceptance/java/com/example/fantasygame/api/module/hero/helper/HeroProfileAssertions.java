package com.example.fantasygame.api.module.hero.helper;

import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.module.hero.model.valueobject.*;

import java.util.Map;

import static com.example.fantasygame.api.module.hero.helper.HeroProfileDataTableParser.parseAbilitiesMap;
import static com.example.fantasygame.api.module.hero.helper.HeroProfileDataTableParser.requireField;
import static org.junit.jupiter.api.Assertions.assertEquals;

public final class HeroProfileAssertions {
    private HeroProfileAssertions() {
    }

    public static void assertProfileFields(HeroProfile profile, Map<String, String> row) {
        assertEquals(
                new Name(requireField(row, "name")),
                profile.name(),
                "Unexpected hero name"
        );
        assertEquals(
                HeroSpecies.valueOf(requireField(row, "species")),
                profile.species(),
                "Unexpected hero species"
        );
        assertEquals(
                HeroClass.valueOf(requireField(row, "class")),
                profile.heroClass(),
                "Unexpected hero class"
        );
        assertEquals(
                Abilities.chosenFromNames(parseAbilitiesMap(requireField(row, "abilities"))),
                profile.abilities(),
                "Unexpected hero abilities"
        );
        assertEquals(
                Integer.parseInt(requireField(row, "level")),
                profile.experience().level(),
                "Unexpected hero level"
        );
        assertEquals(
                Integer.parseInt(requireField(row, "xp")),
                profile.experience().xp(),
                "Unexpected hero xp"
        );
        assertEquals(
                HitPoints.of(Integer.parseInt(requireField(row, "maxHp"))),
                profile.maxHitPoints(),
                "Unexpected hero maxHp"
        );
        assertEquals(
                Integer.parseInt(requireField(row, "maxMagic")),
                profile.maxMagic(),
                "Unexpected hero maxMagic"
        );
        assertEquals(
               AbilityType.valueOf(requireField(row, "dominantAbility")),
                profile.dominantAbility(),
                "Unexpected hero dominantAbility"
        );
        assertEquals(
                WeaponType.valueOf(requireField(row, "startingWeapon")),
                profile.startingWeapon(),
                "Unexpected hero startingWeapon"
        );
        assertEquals(
                ArmorType.valueOf(requireField(row, "startingArmor")),
                profile.startingArmor(),
                "Unexpected hero startingArmor"
        );
    }
}