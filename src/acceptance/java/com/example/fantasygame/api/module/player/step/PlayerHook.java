package com.example.fantasygame.api.module.player.step;

import com.example.fantasygame.api.module.player.context.CucumberPlayerContext;
import io.cucumber.java.Before;


public class PlayerHook {

    final private CucumberPlayerContext ctx;
    public PlayerHook(CucumberPlayerContext ctx) {
        this.ctx = ctx;
    }

    @Before(order = 1)
    public void cleanBeforeScenario() {
          ctx.getRepository().clear();
          ctx.getEventBus().clear();
          ctx.reset();
    }
}
