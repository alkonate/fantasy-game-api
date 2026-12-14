package com.example.fantasygame.api.module.lobby.infrastructure.web;

import com.example.fantasygame.api.module.lobby.application.ChooseHeroCommand;
import com.example.fantasygame.api.module.lobby.application.ChooseHeroUseCase;
import com.example.fantasygame.api.module.lobby.application.JoinLobbyCommand;
import com.example.fantasygame.api.module.lobby.application.JoinLobbyUseCase;
import com.example.fantasygame.api.module.lobby.application.ListOpenLobbiesUseCase;
import com.example.fantasygame.api.module.lobby.application.LobbyDetails;
import com.example.fantasygame.api.module.lobby.application.LobbySummary;
import com.example.fantasygame.api.module.lobby.application.LockLobbyCommand;
import com.example.fantasygame.api.module.lobby.application.LockLobbyUseCase;
import com.example.fantasygame.api.module.lobby.application.OpenLobbyCommand;
import com.example.fantasygame.api.module.lobby.application.OpenLobbyUseCase;
import com.example.fantasygame.api.module.lobby.application.ViewLobbyDetailsCommand;
import com.example.fantasygame.api.module.lobby.application.ViewLobbyDetailsUseCase;
import com.example.fantasygame.api.shared.web.AuthenticatedPlayer;
import com.example.fantasygame.api.shared.web.ForbiddenActionException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/lobbies")
public class LobbyController {
    private final OpenLobbyUseCase openLobby;
    private final ListOpenLobbiesUseCase listOpenLobbies;
    private final ViewLobbyDetailsUseCase viewLobbyDetails;
    private final JoinLobbyUseCase joinLobby;
    private final ChooseHeroUseCase chooseHero;
    private final LockLobbyUseCase lockLobby;

    public LobbyController(OpenLobbyUseCase openLobby, ListOpenLobbiesUseCase listOpenLobbies,
                           ViewLobbyDetailsUseCase viewLobbyDetails, JoinLobbyUseCase joinLobby,
                           ChooseHeroUseCase chooseHero, LockLobbyUseCase lockLobby) {
        this.openLobby = openLobby;
        this.listOpenLobbies = listOpenLobbies;
        this.viewLobbyDetails = viewLobbyDetails;
        this.joinLobby = joinLobby;
        this.chooseHero = chooseHero;
        this.lockLobby = lockLobby;
    }

    /** L1: open a lobby; the authenticated player becomes its host. */
    @PostMapping
    public ResponseEntity<LobbyCreatedResponse> open(AuthenticatedPlayer player) {
        var lobbyId = openLobby.open(new OpenLobbyCommand(player.id())).value();
        return ResponseEntity.created(URI.create("/lobbies/" + lobbyId)).body(new LobbyCreatedResponse(lobbyId));
    }

    /** L2: lobbies a player can join (open and not full). */
    @GetMapping
    public List<LobbySummary> listOpen(AuthenticatedPlayer player) {
        return listOpenLobbies.listOpen();
    }

    /** L2: details of a lobby, for its members only. */
    @GetMapping("/{lobbyId}")
    public LobbyDetails view(AuthenticatedPlayer player, @PathVariable("lobbyId") UUID lobbyId) {
        return viewLobbyDetails.viewDetails(new ViewLobbyDetailsCommand(lobbyId, player.id()));
    }

    /** L3: the authenticated player joins the lobby. */
    @PostMapping("/{lobbyId}/players")
    public ResponseEntity<Void> join(AuthenticatedPlayer player, @PathVariable("lobbyId") UUID lobbyId) {
        joinLobby.join(new JoinLobbyCommand(lobbyId, player.id()));
        return ResponseEntity.created(URI.create("/lobbies/" + lobbyId + "/players/" + player.id())).build();
    }

    /** L5: a member selects one of their heroes; a player only selects for themselves. */
    @PutMapping("/{lobbyId}/players/{playerId}/hero")
    public ResponseEntity<Void> chooseHero(AuthenticatedPlayer player, @PathVariable("lobbyId") UUID lobbyId,
                                           @PathVariable("playerId") UUID playerId,
                                           @RequestBody ChooseHeroRequest request) {
        if (!player.id().equals(playerId)) {
            throw new ForbiddenActionException();
        }
        chooseHero.chooseHero(new ChooseHeroCommand(lobbyId, playerId, request.heroId()));
        return ResponseEntity.noContent().build();
    }

    /** The host locks the lobby: the team is frozen before the game starts. */
    @PostMapping("/{lobbyId}/lock")
    public ResponseEntity<Void> lock(AuthenticatedPlayer player, @PathVariable("lobbyId") UUID lobbyId) {
        lockLobby.lock(new LockLobbyCommand(lobbyId, player.id()));
        return ResponseEntity.noContent().build();
    }
}
