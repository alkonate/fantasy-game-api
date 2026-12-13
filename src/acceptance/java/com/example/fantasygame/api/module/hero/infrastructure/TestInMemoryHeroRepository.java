package com.example.fantasygame.api.module.hero.infrastructure;

import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.module.hero.model.valueobject.HeroProfileId;

import java.util.Optional;

public class TestInMemoryHeroRepository extends InMemoryHeroProfileRepository {

    public Optional<HeroProfile> findById(HeroProfileId id) {
        if (heroes.containsKey(id)) {
            return Optional.of(heroes.get(id));
        }

        return Optional.empty();
    }

    public int count() {
        return heroes.size();
    }

    public void clear(){
        heroes.clear();
    }

}
