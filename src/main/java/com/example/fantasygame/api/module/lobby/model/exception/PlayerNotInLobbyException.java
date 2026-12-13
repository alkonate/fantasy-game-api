package com.example.fantasygame.api.module.lobby.model.exception;

import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import lombok.Getter;

import java.util.Objects;

@Getter
public class PlayerNotInLobbyException extends RuntimeException {
    private final LobbyId lobbyId;
    private final PlayerId playerId;

    public PlayerNotInLobbyException(LobbyId lobbyId, PlayerId playerId) {
        super("Player " + Objects.requireNonNull(playerId, "Player id is required").value()
                + " is not in lobby " + Objects.requireNonNull(lobbyId, "Lobby id is required"));
        this.lobbyId = lobbyId;
        this.playerId = playerId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlayerNotInLobbyException that)) return false;
        return Objects.equals(lobbyId, that.lobbyId) && Objects.equals(playerId, that.playerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lobbyId, playerId);
    }
}
