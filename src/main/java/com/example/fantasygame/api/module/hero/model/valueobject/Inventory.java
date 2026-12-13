package com.example.fantasygame.api.module.hero.model.valueobject;

import com.example.fantasygame.api.module.hero.model.exception.InvalidInventoryException;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Items carried by a hero. Each copy counts as one item; at most 10 items. */
public record Inventory(List<Item> items) {

    public static final int CAPACITY = 10;

    public Inventory {
        Objects.requireNonNull(items, "items is required");
        items.forEach(item -> Objects.requireNonNull(item, "item is required"));
        if (items.size() > CAPACITY) {
            throw new InvalidInventoryException("An inventory holds at most " + CAPACITY + " items.");
        }
        items = List.copyOf(items);
    }

    public static Inventory of(Item... items) {
        return new Inventory(Arrays.asList(items));
    }

    public boolean contains(Item item) {
        return items.contains(item);
    }
}
