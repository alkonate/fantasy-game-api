package com.example.fantasygame.api.module.lobby.application;

import java.util.UUID;

/**
 * @param lobbyId     lobby to view
 * @param requesterId authenticated player asking for the details (trusted identity); must be a member
 */
public record ViewLobbyDetailsCommand(UUID lobbyId, UUID requesterId) {}
