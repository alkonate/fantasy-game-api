package com.example.fantasygame.api.module.lobby.application;

import java.util.UUID;

/**
 * @param lobbyId  lobby to lock
 * @param playerId authenticated player asking to lock (trusted identity); must be the host
 */
public record LockLobbyCommand(UUID lobbyId, UUID playerId) {}
