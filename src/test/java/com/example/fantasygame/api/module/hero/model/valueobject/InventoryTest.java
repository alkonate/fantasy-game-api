package com.example.fantasygame.api.module.hero.model.valueobject;

import com.example.fantasygame.api.module.hero.model.exception.InvalidInventoryException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {

    private static List<Item> daggers(int count) {
        return new ArrayList<>(Collections.nCopies(count, WeaponType.DAGGER));
    }

    @Test
    void shouldAccept_whenInventoryHoldsTenItems() {
        assertEquals(10, new Inventory(daggers(10)).items().size());
    }

    @Test
    void shouldThrowInvalidInventoryException_whenInventoryHoldsElevenItems() {
        assertThrows(InvalidInventoryException.class, () -> new Inventory(daggers(11)));
    }

    @Test
    void shouldCountEachCopy_whenSameItemIsCarriedTwice() {
        assertEquals(2, Inventory.of(WeaponType.DAGGER, WeaponType.DAGGER).items().size());
    }

    @Test
    void shouldContainItem_whenItemIsCarried() {
        assertTrue(Inventory.of(WeaponType.BOW, ArmorType.LEATHER).contains(ArmorType.LEATHER));
    }

    @Test
    void shouldNotContainItem_whenItemIsNotCarried() {
        assertFalse(Inventory.of(WeaponType.BOW).contains(WeaponType.LONGSWORD));
    }

    @Test
    void shouldNotBeModified_whenSourceListChanges() {
        var source = daggers(1);
        var inventory = new Inventory(source);

        source.add(WeaponType.BOW);

        assertEquals(1, inventory.items().size());
    }
}
