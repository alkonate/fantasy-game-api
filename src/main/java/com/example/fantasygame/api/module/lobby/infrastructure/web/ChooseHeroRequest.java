package com.example.fantasygame.api.module.lobby.infrastructure.web;

import java.util.Objects;
import java.util.UUID;

/** Body of {@code PUT /lobbies/{lobbyId}/players/{playerId}/hero}. A missing field makes the request malformed (400). */
public record ChooseHeroRequest(UUID heroId) {
    public ChooseHeroRequest {
        Objects.requireNonNull(heroId, "heroId is required");
    }
}
