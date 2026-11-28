package com.example.fantasygame.api.module.lobby.step;


import com.example.fantasygame.api.module.lobby.context.LobbyCucumberContext;
import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.entity.Player;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyStatus;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import io.cucumber.java.en.Given;

import java.util.List;

public class LobbyGivenSteps {
    private final LobbyCucumberContext ctx;
    public LobbyGivenSteps(LobbyCucumberContext ctx) {
        this.ctx = ctx;
    }
    @Given("Je suis déjà dans un lobby ouvert")
    public void JeSuisDansUnLobbyOuvert() throws Exception {
        ctx.prepare(() -> {
            LobbyId lobbyId = LobbyId.generate();
            PlayerId hostId = PlayerId.generate();

            Lobby existingOpenLobby = Lobby.restore()
                    .withId(lobbyId)
                    .hostedBy(hostId)
                    .withPlayers(List.of(
                            Player.of(hostId),
                            Player.of(ctx.getCurrentPlayerId())
                    ))
                    .status(LobbyStatus.OPEN)
                    .build();

            ctx.getRepository().save(existingOpenLobby);
            ctx.setCurrentLobbyId(lobbyId);
        });
    }
}
