package com.example.fantasygame.api.module.hero.step;

import com.example.fantasygame.api.module.hero.context.CucumberHeroProfilContext;
import com.example.fantasygame.api.module.hero.model.HeroProfile;
import io.cucumber.java.en.Given;

import static com.example.fantasygame.api.module.hero.helper.HeroProfileTestFixtures.aHeroProfile;

public class HeroProfilGivenSteps {
    private final CucumberHeroProfilContext ctx;

    public HeroProfilGivenSteps(CucumberHeroProfilContext context) {
        this.ctx = context;
    }

    @Given("Un profil de héros de nom {string} existe")
    public void unProfilDeHeroDeNomExiste(String name) {
        ctx.prepare(() -> {
            HeroProfile existingProfile = aHeroProfile(name);
            ctx.getRepository().save(existingProfile);
            ctx.setTargetHeroProfileId(existingProfile.id());
        });
    }
}
