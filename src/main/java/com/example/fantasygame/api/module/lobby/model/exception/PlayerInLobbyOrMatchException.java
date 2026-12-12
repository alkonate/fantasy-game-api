package com.example.fantasygame.api.module.lobby.model.exception;

import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import lombok.Getter;

import java.util.Objects;

public class PlayerInLobbyOrMatchException extends RuntimeException {
    @Getter
    private final PlayerId playerId;

    public PlayerInLobbyOrMatchException(PlayerId playerId ) {
        super("Player " + playerId + " is already in a match");
        this.playerId = Objects.requireNonNull(playerId, "Player id is required");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlayerInLobbyOrMatchException that)) return false;
        return Objects.equals(playerId, that.playerId)
                && Objects.equals(getMessage(), that.getMessage());
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerId, getMessage());
    }
}