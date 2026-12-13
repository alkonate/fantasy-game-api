package com.example.fantasygame.api.module.hero.model;

import com.example.fantasygame.api.module.hero.model.valueobject.*;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Accessors(fluent = true)
@Getter
public final class HeroProfile {

    private final HeroProfileId id;
    private final PlayerId playerId;
    private final Name name;
    private final HeroSpecies species;
    private final HeroClass heroClass;
    private final Abilities abilities;      // final values: chosen + species bonus, max 20
    private final Experience experience;
    private final HitPoints maxHitPoints;
    private final WeaponType equippedWeapon;
    private final ArmorType equippedArmor; // null: no armor
    private final Inventory inventory;
    private final Instant createdAt;

    private HeroProfile(HeroProfileId id, PlayerId playerId, Name name, HeroSpecies species,
                        HeroClass heroClass, Abilities abilities, Experience experience,
                        HitPoints maxHp,
                        WeaponType equippedWeapon, ArmorType equippedArmor, Inventory inventory,
                        Instant createdAt) {
        this.id = id;
        this.playerId = playerId;
        this.name = name;
        this.species = species;
        this.heroClass = heroClass;
        this.abilities = abilities;
        this.experience = experience;
        this.maxHitPoints = maxHp;
        this.equippedWeapon = equippedWeapon;
        this.equippedArmor = equippedArmor;
        this.inventory = inventory;
        this.createdAt = createdAt;
    }

    /** New profile: level 1, 0 XP, starting gear of its class equipped and carried. */
    public static HeroProfile create(PlayerId playerId, Name name, HeroSpecies species,
                                     HeroClass heroClass, Abilities chosenAbilities, Instant createdAt) {
        Objects.requireNonNull(playerId, "host is required");
        Objects.requireNonNull(name, "name is required");
        Objects.requireNonNull(species, "species is required");
        Objects.requireNonNull(heroClass, "heroClass is required");
        Objects.requireNonNull(chosenAbilities, "chosenAbilities is required");
        Objects.requireNonNull(createdAt, "createdAt is required");

        Abilities abilities = chosenAbilities.withBonuses(species.modifiers());   // bonuses, cap at 20

        HitPoints maxHp = HitPoints.atLevelOne(
                heroClass.baseHp(), abilities.modifier(AbilityType.CONSTITUTION));

        WeaponType weapon = heroClass.startingWeapon();
        Optional<ArmorType> armor = heroClass.startingArmor();
        List<Item> items = new ArrayList<>(List.of(weapon));
        armor.ifPresent(items::add);
        Inventory inventory = new Inventory(items);

        return new HeroProfile(HeroProfileId.generate(), playerId, name, species, heroClass,
                abilities, Experience.none(), maxHp, weapon, armor.orElse(null), inventory, createdAt);
    }

    /** Rebuilds a stored profile without applying creation rules (used by repositories and test givens). */
    public static HeroProfile restore(HeroProfileId id, PlayerId playerId, Name name, HeroSpecies species,
                                      HeroClass heroClass, Abilities abilities, Experience experience,
                                      HitPoints maxHp, WeaponType equippedWeapon, Optional<ArmorType> equippedArmor,
                                      Inventory inventory, Instant createdAt) {
        return new HeroProfile(id, playerId, name, species, heroClass, abilities, experience, maxHp,
                equippedWeapon, equippedArmor.orElse(null), inventory, createdAt);
    }

    // Derived from the class: never stored, so never inconsistent
    public Optional<ArmorType> equippedArmor() { return Optional.ofNullable(equippedArmor); }

    public int maxMagic()                 { return heroClass.maxMagic(); }
    public AbilityType dominantAbility()  { return heroClass.dominantAbility(); }

    @Override public boolean equals(Object o) {
        return o instanceof HeroProfile other && id.equals(other.id);
    }
    @Override public int hashCode() { return id.hashCode(); }
}