package com.example.fantasygame.api.module.lobby.application;

import com.example.fantasygame.api.module.lobby.model.Lobby;

import java.util.Objects;
import java.util.UUID;

/** Read model of a lobby in the list of open lobbies. */
public record LobbySummary(UUID lobbyId, UUID hostId, int playerCount, int maxPlayers) {

    public static LobbySummary of(Lobby lobby) {
        Objects.requireNonNull(lobby, "lobby must not be null");
        return new LobbySummary(
                lobby.getId().value(),
                lobby.getHostId().value(),
                lobby.getPlayers().size(),
                Lobby.MAX_PLAYERS);
    }
}
