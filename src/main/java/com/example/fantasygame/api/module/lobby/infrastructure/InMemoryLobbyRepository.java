package com.example.fantasygame.api.module.lobby.infrastructure;

import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.LobbyRepository;
import com.example.fantasygame.api.module.lobby.model.entity.Player;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryLobbyRepository implements LobbyRepository {
    protected final Map<LobbyId, Lobby> lobbies = new HashMap<>();

    @Override
    public Lobby save(Lobby lobby) {
        lobbies.put(lobby.getId(), lobby);
        return lobby;
    }

    @Override
    public Optional<Lobby> findById(LobbyId id) {
        return Optional.ofNullable(lobbies.get(id));
    }

    @Override
    public boolean existsActiveLobbyWithPlayer(PlayerId playerId) {
        return lobbies.values().stream()
                .filter(lobby -> !lobby.isClosed())
                .anyMatch(lobby -> lobby.hasPlayer(playerId));
    }

    @Override
    public List<Lobby> findAll() {
        return List.copyOf(lobbies.values());
    }
}
