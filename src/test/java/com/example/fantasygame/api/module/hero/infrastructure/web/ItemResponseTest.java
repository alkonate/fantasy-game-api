package com.example.fantasygame.api.module.hero.infrastructure.web;

import com.example.fantasygame.api.module.hero.model.valueobject.ArmorType;
import com.example.fantasygame.api.module.hero.model.valueobject.WeaponType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemResponseTest {

    @Test
    void shouldUseALowerCaseIdWithDashes_whenCodeHasAnUnderscore() {
        assertEquals(new ItemResponse("chain-mail", "Armure de mailles"), ItemResponse.of("CHAIN_MAIL"));
    }

    @Test
    void shouldBeNull_whenThereIsNoItem() {
        assertNull(ItemResponse.of(null));
    }

    @ParameterizedTest
    @EnumSource(WeaponType.class)
    void shouldHaveAName_whenItemIsAWeapon(WeaponType weapon) {
        assertNotNull(ItemResponse.of(weapon.name()).name());
    }

    @ParameterizedTest
    @EnumSource(ArmorType.class)
    void shouldHaveAName_whenItemIsAnArmor(ArmorType armor) {
        assertNotNull(ItemResponse.of(armor.name()).name());
    }
}
