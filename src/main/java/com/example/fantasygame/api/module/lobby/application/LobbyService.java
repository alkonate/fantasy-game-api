package com.example.fantasygame.api.module.lobby.application;

import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.LobbyRepository;
import com.example.fantasygame.api.module.lobby.model.exception.PlayerAlreadyInLobbyException;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;
import com.example.fantasygame.api.shared.contracts.lobby.LobbyOpenedIntegrationEvent;

public class LobbyService implements OpenLobbyUseCase, JoinLobbyUseCase {
    private final LobbyRepository repository;
    private final IntegrationEventBus bus;

    public LobbyService(LobbyRepository repository, IntegrationEventBus bus) {
        this.repository = repository;
        this.bus = bus;
    }

    @Override
    public LobbyId open(OpenLobbyCommand cmd) {
        var hostId = new PlayerId(cmd.host());

        if (repository.existWithPlayerId(hostId)) {
            throw new PlayerAlreadyInLobbyException("Player with id " + cmd.host() + " is already in a lobby");
        }

        var lobbyId = repository.save(Lobby.open(hostId)).getId();

        bus.publish(new LobbyOpenedIntegrationEvent(new LobbyOpenedIntegrationEvent.Payload(lobbyId.value())));

        return lobbyId;
    }

    @Override
    public void join(JoinLobbyCommand cmd) {
//        var lobbyId = new LobbyId(cmd.lobbyId());
//        var player = new PlayerId(cmd.host());
//
//        var lobby = repository.findById(lobbyId)
//                .orElseThrow(() -> new LobbyNotFoundException("Lobby with id " + cmd.lobbyId() + " not found"));
//
//        // Client clarification: a player can only be in one lobby at a time
//        if (repository.findByHostId(player)) {
//            throw new PlayerAlreadyInLobbyException("Player with id " + cmd.host() + " is already in a lobby");
//        }

//        repository.save(lobby.join(player));   // the lobby refuses if it is full or closed
//
//        bus.publish(new PlayerJoinedLobbyIntegrationEvent(
//                new PlayerJoinedLobbyIntegrationEvent.Payload(lobbyId.value())));
    }
}
