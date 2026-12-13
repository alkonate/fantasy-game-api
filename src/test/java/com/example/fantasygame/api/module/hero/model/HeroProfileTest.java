package com.example.fantasygame.api.module.hero.model;

import com.example.fantasygame.api.module.hero.model.exception.InvalidAbilityException;
import com.example.fantasygame.api.module.hero.model.valueobject.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Assembly only: the rules of each value object (name format, 3 to 18, cap at 20,
 * modifier, HP minimum...) are tested in their own test class.
 */
class HeroProfileTest {

    private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

    // --- Helpers ---

    private static Map<AbilityType, Integer> all() {
        Map<AbilityType, Integer> map = new EnumMap<>(AbilityType.class);
        for (AbilityType type : AbilityType.values()) map.put(type, 10);
        return map;
    }

    private static Map<AbilityType, Integer> allExcept(AbilityType type, int value) {
        var map = all();
        map.put(type, value);
        return map;
    }

    private static HeroProfile profile(HeroSpecies species, HeroClass heroClass, Map<AbilityType, Integer> abilities) {
        return HeroProfile.create(PlayerId.generate(), new Name("Yal"), species, heroClass, Abilities.chosen(abilities), CREATED_AT);
    }

    // --- Starting state ---

    @Test
    void shouldStartAtLevelOne_whenProfileIsCreated() {
        assertEquals(1, profile(HeroSpecies.HUMAN, HeroClass.WARRIOR, all()).experience().level());
    }

    @Test
    void shouldStartWithNoExperience_whenProfileIsCreated() {
        assertEquals(0, profile(HeroSpecies.HUMAN, HeroClass.WARRIOR, all()).experience().xp());
    }

    // --- Identity and chosen data ---

    @Test
    void shouldKeepChosenIdentity_whenProfileIsCreated() {
        var playerId = PlayerId.generate();

        var profile = HeroProfile.create(playerId, new Name("Aria"), HeroSpecies.ELF, HeroClass.MAGE, Abilities.chosen(all()), CREATED_AT);

        assertEquals(playerId, profile.playerId());
        assertEquals(new Name("Aria"), profile.name());
        assertEquals(HeroSpecies.ELF, profile.species());
        assertEquals(HeroClass.MAGE, profile.heroClass());
        assertEquals(CREATED_AT, profile.createdAt());
    }

    @Test
    void shouldGenerateDifferentIds_whenTwoProfilesAreCreated() {
        assertNotEquals(
                profile(HeroSpecies.HUMAN, HeroClass.WARRIOR, all()).id(),
                profile(HeroSpecies.HUMAN, HeroClass.WARRIOR, all()).id());
    }

    // --- Species bonuses are applied after the chosen scores ---

    @Test
    void shouldApplySpeciesBonus_whenProfileIsCreated() {
        var profile = profile(HeroSpecies.ELF, HeroClass.MAGE, all());

        assertEquals(12, profile.abilities().get(AbilityType.DEXTERITY).score());      // +2
        assertEquals(11, profile.abilities().get(AbilityType.INTELLIGENCE).score());   // +1
    }

    @Test
    void shouldLeaveAbilitiesWithoutBonusUntouched_whenProfileIsCreated() {
        var profile = profile(HeroSpecies.ELF, HeroClass.MAGE, all());

        assertEquals(10, profile.abilities().get(AbilityType.STRENGTH).score());
    }

    @Test
    void shouldApplySpeciesPenalty_whenSpeciesIsOrc() {
        var profile = profile(HeroSpecies.ORC, HeroClass.WARRIOR, all());

        assertEquals(9, profile.abilities().get(AbilityType.INTELLIGENCE).score());    // -1
    }

    // --- Max HP: class base + modifier of the FINAL Constitution ---

    @Test
    void shouldComputeMaxHp_whenExampleFromTheRulesIsUsed() {
        // Warrior (12), final Constitution 16 => +3 => 15. Human adds +1: choose 15.
        var profile = profile(HeroSpecies.HUMAN, HeroClass.WARRIOR, allExcept(AbilityType.CONSTITUTION, 15));

        assertEquals(15, profile.maxHitPoints().value());
    }

    @Test
    void shouldUseConstitutionAfterSpeciesBonus_whenMaxHpIsComputed() {
        // Dwarf: chosen 14 + 2 = 16 => +3 => 15 (using 14 directly would give +2 => 14)
        var profile = profile(HeroSpecies.DWARF, HeroClass.WARRIOR, allExcept(AbilityType.CONSTITUTION, 14));

        assertEquals(15, profile.maxHitPoints().value());
    }

    @Test
    void shouldRoundModifierDown_whenFinalConstitutionIsOdd() {
        // Scenario of the feature: Human, chosen 4 + 1 = 5 => floor(-2.5) = -3 => 12 - 3 = 9
        var profile = profile(HeroSpecies.HUMAN, HeroClass.WARRIOR, allExcept(AbilityType.CONSTITUTION, 4));

        assertEquals(9, profile.maxHitPoints().value());
    }

    @Test
    void shouldUseClassBaseHp_whenClassIsMage() {
        // Elf has no Constitution bonus; Constitution 10 => +0 => 6
        assertEquals(6, profile(HeroSpecies.ELF, HeroClass.MAGE, all()).maxHitPoints().value());
    }

    // --- Data derived from the class ---

    @Test
    void shouldExposeMaxMagicOfTheClass_whenProfileIsCreated() {
        assertEquals(10, profile(HeroSpecies.ELF, HeroClass.MAGE, all()).maxMagic());
    }

    @Test
    void shouldExposeDominantAbilityOfTheClass_whenProfileIsCreated() {
        assertEquals(AbilityType.INTELLIGENCE, profile(HeroSpecies.ELF, HeroClass.MAGE, all()).dominantAbility());
    }

    // --- Starting gear ---

    @Test
    void shouldEquipStartingWeaponOfTheClass_whenProfileIsCreated() {
        assertEquals(WeaponType.LONGSWORD, profile(HeroSpecies.DWARF, HeroClass.WARRIOR, all()).equippedWeapon());
    }

    @Test
    void shouldEquipStartingArmorOfTheClass_whenProfileIsCreated() {
        assertEquals(Optional.of(ArmorType.CHAIN_MAIL), profile(HeroSpecies.DWARF, HeroClass.WARRIOR, all()).equippedArmor());
    }

    @Test
    void shouldCarryStartingWeaponAndArmor_whenProfileIsCreated() {
        assertEquals(Inventory.of(WeaponType.BOW, ArmorType.LEATHER),
                profile(HeroSpecies.ELF, HeroClass.RANGER, all()).inventory());
    }

    @Test
    void shouldCarryOnlyStartingWeapon_whenClassStartsWithoutArmor() {
        var mage = profile(HeroSpecies.ELF, HeroClass.MAGE, all());

        assertEquals(Optional.empty(), mage.equippedArmor());
        assertEquals(Inventory.of(WeaponType.STAFF), mage.inventory());
    }

    // --- Rejections (the rule itself is tested on the value object) ---

    @Test
    void shouldRejectChosenScoreAboveEighteen_whenProfileIsCreated() {
        assertThrows(InvalidAbilityException.class,
                () -> profile(HeroSpecies.HUMAN, HeroClass.WARRIOR, allExcept(AbilityType.STRENGTH, 19)));
    }

    @Test
    void shouldRejectChosenScoreBelowThree_whenProfileIsCreated() {
        assertThrows(InvalidAbilityException.class,
                () -> profile(HeroSpecies.HUMAN, HeroClass.WARRIOR, allExcept(AbilityType.STRENGTH, 2)));
    }

    @Test
    void shouldRejectMissingAbility_whenProfileIsCreated() {
        var incomplete = all();
        incomplete.remove(AbilityType.CHARISMA);

        assertThrows(InvalidAbilityException.class,
                () -> profile(HeroSpecies.HUMAN, HeroClass.WARRIOR, incomplete));
    }

    @Test
    void shouldRequireEveryArgument_whenProfileIsCreated() {
        var playerId = PlayerId.generate();
        var name = new Name("Yal");
        var abilities = Abilities.chosen(all());
        assertThrows(NullPointerException.class,
                () -> HeroProfile.create(null, name, HeroSpecies.HUMAN, HeroClass.WARRIOR, abilities, CREATED_AT));
        assertThrows(NullPointerException.class,
                () -> HeroProfile.create(playerId, null, HeroSpecies.HUMAN, HeroClass.WARRIOR, abilities, CREATED_AT));
        assertThrows(NullPointerException.class,
                () -> HeroProfile.create(playerId, name, null, HeroClass.WARRIOR, abilities, CREATED_AT));
        assertThrows(NullPointerException.class,
                () -> HeroProfile.create(playerId, name, HeroSpecies.HUMAN, null, abilities, CREATED_AT));
        assertThrows(NullPointerException.class,
                () -> HeroProfile.create(playerId, name, HeroSpecies.HUMAN, HeroClass.WARRIOR, abilities, null));
    }
}
