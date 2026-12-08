package com.example.fantasygame.api.module.hero.step;

import com.example.fantasygame.api.module.hero.context.CucumberHeroProfilContext;
import io.cucumber.java.Before;


public class HeroProfilHook {

    final private CucumberHeroProfilContext ctx;
    public HeroProfilHook(CucumberHeroProfilContext ctx) {
        this.ctx = ctx;
    }

    @Before(order = 1)
    public void cleanBeforeScenario() {
        ctx.getRepository().clear();
        ctx.getBus().clear();
        ctx.reset();
    }
}
