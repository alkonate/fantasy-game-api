package com.example.fantasygame.api.module.hero.helper;

import com.example.fantasygame.api.module.hero.application.CreateHeroProfileCommand;
import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.module.hero.model.valueobject.*;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static com.example.fantasygame.api.module.hero.helper.HeroProfileDataTableParser.parseAbilitiesMap;
import static com.example.fantasygame.api.module.hero.helper.HeroProfileDataTableParser.requireField;

public final class HeroProfileTestFixtures {
    private HeroProfileTestFixtures() {
    }

    public static CreateHeroProfileCommand createHeroProfileCommandFrom(Map<String, String> row, UUID playerId) {
        Objects.requireNonNull(playerId);
        Objects.requireNonNull(row);
        String name = requireField(row, "name");
        String species = requireField(row, "species");
        String heroClass = requireField(row, "heroClass");
        Map<String,Integer> abilities = parseAbilitiesMap(requireField(row, "abilities"));
        return new CreateHeroProfileCommand(playerId,name, species, heroClass, abilities);
    }


    public static CreateHeroProfileCommand createHeroProfileCommandWithName(UUID playerId, String name) {
        return new CreateHeroProfileCommand(
                playerId,
                name,
                "HUMAN",
                "WARRIOR",
                HeroProfileDataTableParser.parseAbilitiesMap(
                        "STRENGTH 4, DEXTERITY 9, CONSTITUTION 4, INTELLIGENCE 12, WISDOM 8, CHARISMA 15"
                )
        );
    }

    public static HeroProfile aHeroProfile() {
        return aHeroProfile("Yal");
    }

    public static HeroProfile aHeroProfile(String name) {
        return HeroProfile.create(
                PlayerId.generate(),
                new Name(name),
                HeroSpecies.HUMAN,
                HeroClass.WARRIOR,
                defaultAbilities()
        );
    }

    public static Abilities defaultAbilities() {
        Map<String, Integer> parsed = HeroProfileDataTableParser.parseAbilitiesMap(
                "STRENGTH 4, DEXTERITY 9, CONSTITUTION 4, INTELLIGENCE 12, WISDOM 8, CHARISMA 15"
        );
        return Abilities.chosenFromNames(parsed);
    }
}
