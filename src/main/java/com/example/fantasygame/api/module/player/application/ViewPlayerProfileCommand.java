package com.example.fantasygame.api.module.player.application;

import java.util.UUID;

/**
 * @param requesterId authenticated player asking for the profile (trusted identity)
 * @param playerId    player whose profile is requested
 */
public record ViewPlayerProfileCommand(UUID requesterId, UUID playerId) {}
