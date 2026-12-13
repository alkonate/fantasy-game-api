package com.example.fantasygame.api.module.lobby.infrastructure;

import com.example.fantasygame.api.module.lobby.application.HeroGateway;
import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;

import java.util.HashMap;
import java.util.Map;

public final class FakeHeroGateway implements HeroGateway {
    private final Map<HeroId, PlayerId> ownerByHero = new HashMap<>();

    public void addHero(HeroId heroId, PlayerId ownerId) {
        ownerByHero.put(heroId, ownerId);
    }

    public void clear() {
        ownerByHero.clear();
    }

    @Override
    public boolean isOwnedBy(HeroId heroId, PlayerId playerId) {
        return playerId.equals(ownerByHero.get(heroId));
    }
}
