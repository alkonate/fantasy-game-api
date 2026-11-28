package com.example.fantasygame.api.module.lobby.step;

import com.example.fantasygame.api.module.lobby.application.OpenLobbyCommand;
import com.example.fantasygame.api.module.lobby.context.LobbyCucumberContext;
import io.cucumber.java.en.When;

public class LobbyWhenSteps {
    private final LobbyCucumberContext ctx;

    public LobbyWhenSteps(LobbyCucumberContext lobbyCucumberContext) {
        this.ctx = lobbyCucumberContext;
    }

    @When("J'ouvre un lobby")
    public void jOuvreUnLobby() {
        ctx.execute(() -> {
            var cmd = new OpenLobbyCommand(ctx.getCurrentPlayerId().value());
            var id = ctx.getLobbyService().open(cmd);
            ctx.setCurrentLobbyId(id);
            return id;
        });
    }

    @When("Je rejoins le lobby")
    public void JeRejoinsLobby() {

    }
}
