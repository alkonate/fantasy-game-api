package com.example.fantasygame.api.module.lobby.application;

import com.example.fantasygame.api.module.lobby.model.exception.LobbyNotFoundException;
import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.LobbyRepository;
import com.example.fantasygame.api.module.lobby.model.exception.HeroNotFoundException;
import com.example.fantasygame.api.module.lobby.model.exception.PlayerInLobbyOrMatchException;
import com.example.fantasygame.api.module.lobby.model.exception.PlayerNotInLobbyException;
import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;
import com.example.fantasygame.api.shared.contracts.lobby.HeroChosenInLobbyEvent;
import com.example.fantasygame.api.shared.contracts.lobby.LobbyLockedEvent;
import com.example.fantasygame.api.shared.contracts.lobby.LobbyOpenEvent;
import com.example.fantasygame.api.shared.contracts.lobby.PlayerJoinedLobbyEvent;

import java.util.List;

public class LobbyService implements OpenLobbyUseCase, JoinLobbyUseCase, ListOpenLobbiesUseCase, ChooseHeroUseCase,
        ViewLobbyDetailsUseCase, LockLobbyUseCase {
    private final LobbyRepository repository;
    private final IntegrationEventBus bus;
    private final MatchGateway matchService;
    private final HeroGateway heroGateway;

    public LobbyService(LobbyRepository repository, IntegrationEventBus bus, MatchGateway matchService, HeroGateway heroGateway) {
        this.repository = repository;
        this.bus = bus;
        this.matchService = matchService;
        this.heroGateway = heroGateway;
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

        bus.publish(LobbyOpenEvent.of(lobbyId.value(),hostId.value()));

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

            bus.publish(PlayerJoinedLobbyEvent.of(lobbyId.value(),playerId.value()));
    }

    @Override
    public List<LobbySummary> listOpen() {
        return repository.findAll().stream()
                .filter(Lobby::isJoinable)
                .map(LobbySummary::of)
                .toList();
    }

    @Override
    public void chooseHero(ChooseHeroCommand cmd) {
        var lobbyId = new LobbyId(cmd.lobbyId());
        var playerId = new PlayerId(cmd.playerId());
        var heroId = new HeroId(cmd.heroId());

        var lobby = repository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException(lobbyId));

        if (!heroGateway.isOwnedBy(heroId, playerId)) {
            throw new HeroNotFoundException(heroId);
        }

        lobby.chooseHero(playerId, heroId);
        repository.save(lobby);

        bus.publish(HeroChosenInLobbyEvent.of(lobbyId.value(), playerId.value()));
    }

    @Override
    public LobbyDetails viewDetails(ViewLobbyDetailsCommand cmd) {
        var lobbyId = new LobbyId(cmd.lobbyId());
        var requesterId = new PlayerId(cmd.requesterId());

        var lobby = repository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException(lobbyId));

        if (!lobby.hasPlayer(requesterId)) {
            throw new PlayerNotInLobbyException(lobbyId, requesterId);
        }

        return LobbyDetails.of(lobby);
    }

    @Override
    public void lock(LockLobbyCommand cmd) {
        var lobbyId = new LobbyId(cmd.lobbyId());
        var playerId = new PlayerId(cmd.playerId());

        var lobby = repository.findById(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException(lobbyId));

        lobby.lock(playerId);
        repository.save(lobby);

        bus.publish(LobbyLockedEvent.of(lobbyId.value()));
    }
}
