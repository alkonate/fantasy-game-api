package com.example.fantasygame.api.module.lobby.model.exception;

import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import lombok.Getter;

import java.util.Objects;

/** At least one member of the lobby has not chosen a hero yet. */
public class HeroNotChosenException extends RuntimeException {
    @Getter
    private final LobbyId lobbyId;

    public HeroNotChosenException(LobbyId lobbyId) {
        super("Every member of lobby " + Objects.requireNonNull(lobbyId, "Lobby id is required")
                + " must choose a hero");
        this.lobbyId = lobbyId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HeroNotChosenException that)) return false;
        return Objects.equals(lobbyId, that.lobbyId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lobbyId);
    }
}
