package com.example.fantasygame.api.module.lobby.infrastructure;

import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestInMemoryLobbyRepository extends InMemoryLobbyRepository {
    public void clear() {
        lobbies.clear();
    }
}
