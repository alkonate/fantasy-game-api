package com.example.fantasygame.api.module.lobby.application;

import com.example.fantasygame.api.module.lobby.model.Error.LobbyNotFoundException;
import com.example.fantasygame.api.module.lobby.model.Error.LobbyNotOpenException;
import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.LobbyRepository;
import com.example.fantasygame.api.module.lobby.model.Error.PlayerInLobbyOrMatchException;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;
import com.example.fantasygame.api.shared.contracts.lobby.LobbyOpenIntegrationEvent;
import com.example.fantasygame.api.shared.contracts.lobby.PlayerJoinedLobbyIntegrationEvent;

public class LobbyService implements OpenLobbyUseCase, JoinLobbyUseCase {
    private final LobbyRepository repository;
    private final IntegrationEventBus bus;
    private final MatchGateway matchService;

    public LobbyService(LobbyRepository repository, IntegrationEventBus bus, MatchGateway matchService) {
        this.repository = repository;
        this.bus = bus;
        this.matchService = matchService;
    }

    @Override
    public LobbyId open(OpenLobbyCommand cmd) {
        var hostId = new PlayerId(cmd.host());

        if(matchService.isInLiveMatch(hostId)) {
            throw new PlayerInLobbyOrMatchException(hostId);
        }

        if (repository.existsActiveLobbyWithPlayer(hostId)) {
            throw new PlayerInLobbyOrMatchException(hostId);
        }

        var lobbyId = repository.save(Lobby.open(hostId)).getId();

        bus.publish(LobbyOpenIntegrationEvent.of(lobbyId.value(),hostId.value()));

        return lobbyId;
    }

    @Override
    public void join(JoinLobbyCommand cmd) {
        var lobbyId = new LobbyId(cmd.lobbyId());
        var playerId = new PlayerId(cmd.playerId());

        var lobbyFound = repository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException(lobbyId));

        if(matchService.isInLiveMatch(playerId)) {
            throw new PlayerInLobbyOrMatchException(playerId);
        }

        lobbyFound.join(playerId);
            repository.save(lobbyFound);

            bus.publish(PlayerJoinedLobbyIntegrationEvent.of(lobbyId.value(),playerId.value()));
    }
}
