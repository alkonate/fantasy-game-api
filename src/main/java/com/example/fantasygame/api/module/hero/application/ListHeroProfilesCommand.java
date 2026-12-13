package com.example.fantasygame.api.module.hero.application;

import java.util.UUID;

/**
 * @param requesterId authenticated player asking for the list (trusted identity)
 * @param playerId    player whose hero profiles are requested
 */
public record ListHeroProfilesCommand(UUID requesterId, UUID playerId) {}
