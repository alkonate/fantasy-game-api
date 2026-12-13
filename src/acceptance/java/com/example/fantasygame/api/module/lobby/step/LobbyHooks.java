package com.example.fantasygame.api.module.lobby.step;

import com.example.fantasygame.api.module.lobby.context.LobbyCucumberContext;
import io.cucumber.java.Before;

public class LobbyHooks {

    private final LobbyCucumberContext ctx;

    public LobbyHooks(LobbyCucumberContext ctx) {
        this.ctx = ctx;
    }

    @Before(order = 1)
    public void cleanBeforeScenario() {
        ctx.getRepository().clear();
        ctx.getBus().clear();
        ctx.getMatchGateway().clear();
        ctx.getHeroGateway().clear();
        ctx.reset();
    }
}
