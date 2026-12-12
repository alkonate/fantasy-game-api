package com.example.fantasygame.api.module.lobby.model.exception;

import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import lombok.Getter;

import java.util.Objects;

public class LobbyNotOpenException extends RuntimeException {
    @Getter
    private final LobbyId lobbyId;

    public LobbyNotOpenException(LobbyId lobbyId) {
        super("Lobby  " + lobbyId + " is not open");
        this.lobbyId = Objects.requireNonNull(lobbyId, "Lobby id is required");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LobbyNotOpenException that)) return false;
        return Objects.equals(lobbyId, that.lobbyId)
                && Objects.equals(getMessage(), that.getMessage());
    }

    @Override
    public int hashCode() {
        return Objects.hash(lobbyId, getMessage());
    }
}
