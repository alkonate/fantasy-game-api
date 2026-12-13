package com.example.fantasygame.api.module.hero.step;

import com.example.fantasygame.api.module.hero.context.CucumberHeroProfilContext;
import com.example.fantasygame.api.module.hero.model.valueobject.PlayerId;
import io.cucumber.java.en.Given;

import static com.example.fantasygame.api.module.hero.helper.HeroProfileTestFixtures.aHeroProfile;

public class HeroProfilGivenSteps {
    private final CucumberHeroProfilContext ctx;

    public HeroProfilGivenSteps(CucumberHeroProfilContext context) {
        this.ctx = context;
    }

    @Given("Le joueur possède déjà un profil de héros nommé {string}")
    public void leJoueurPossedeUnProfilDeHeroDeNom(String name) {
        ctx.prepare(() -> ctx.getRepository().save(aHeroProfile(name, ctx.getPlayerId())));
    }

    @Given("Un autre joueur possède déjà un profil de héros nommé {string}")
    public void unAutreJoueurPossedeUnProfilDeHeroDeNom(String name) {
        ctx.prepare(() -> ctx.getRepository().save(aHeroProfile(name, PlayerId.generate())));
    }
}
