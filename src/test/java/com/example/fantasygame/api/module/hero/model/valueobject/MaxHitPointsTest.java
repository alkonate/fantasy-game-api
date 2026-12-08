package com.example.fantasygame.api.module.hero.model.valueobject;

import com.example.fantasygame.api.module.hero.model.Exception.InvalidHitPointsException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MaxHitPointsTest {

    // --- Level 1 ---

    @Test
    void shouldAddConstitutionModifierToClassBase_whenCreatedAtLevelOne() {
        // Example from the rules: Warrior (12) with Constitution 16 (+3) => 15
        assertEquals(15, HitPoints.atLevelOne(12, 3).value());
    }

    @Test
    void shouldSubtractConstitutionPenalty_whenModifierIsNegative() {
        assertEquals(9, HitPoints.atLevelOne(12, -3).value());
    }

    @Test
    void shouldNeverBeBelowOne_whenPenaltyExceedsClassBase() {
        assertEquals(1, HitPoints.atLevelOne(2, -4).value());
    }

    // --- Level up ---

    @Test
    void shouldGainHalfClassBasePlusModifier_whenLevelingUp() {
        // Warrior: 12 / 2 + 3 = 9
        assertEquals(24, new HitPoints(15).afterLevelUp(12, 3).value());
    }

    @Test
    void shouldRoundHalfClassBaseDown_whenClassBaseIsOdd() {
        // base 5 / 2 = 2, + 0
        assertEquals(12, new HitPoints(10).afterLevelUp(5, 0).value());
    }

    @Test
    void shouldGainAtLeastOne_whenModifierWouldCancelTheGain() {
        // Mage: 6 / 2 - 4 = -1 => minimum gain is 1
        assertEquals(8, new HitPoints(7).afterLevelUp(6, -4).value());
    }

    @Test
    void shouldNotModifyOriginal_whenLevelingUp() {
        var original = new HitPoints(15);
        original.afterLevelUp(12, 3);
        assertEquals(15, original.value());
    }

    // --- Invalid values ---

    @Test
    void shouldThrowInvalidHitPointsException_whenValueIsBelowOne() {
        assertThrows(InvalidHitPointsException.class, () -> new HitPoints(0));
    }
}
