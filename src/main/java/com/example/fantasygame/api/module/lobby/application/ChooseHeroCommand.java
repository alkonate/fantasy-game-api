package com.example.fantasygame.api.module.lobby.application;

import java.util.UUID;

/**
 * @param playerId authenticated player choosing a hero for themselves (trusted identity)
 * @param heroId   hero profile chosen
 */
public record ChooseHeroCommand(UUID lobbyId, UUID playerId, UUID heroId) {}
