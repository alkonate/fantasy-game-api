package com.example.fantasygame.api.module.lobby.application;

import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;

/** What the lobby needs to know about hero profiles (owned by the hero context). */
public interface HeroGateway {
    boolean isOwnedBy(HeroId heroId, PlayerId playerId);
}
