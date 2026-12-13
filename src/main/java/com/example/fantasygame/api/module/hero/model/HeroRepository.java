package com.example.fantasygame.api.module.hero.model;

import com.example.fantasygame.api.module.hero.model.valueobject.Name;
import com.example.fantasygame.api.module.hero.model.valueobject.PlayerId;

import java.util.List;
import java.util.Optional;

public interface HeroRepository {
    HeroProfile save(HeroProfile hero);
    Optional<HeroProfile> findByName(Name name);
    List<HeroProfile> findByPlayerId(PlayerId playerId);
}
