package com.example.fantasygame.api.module.hero.step;

import com.example.fantasygame.api.module.hero.application.CreateHeroProfileCommand;
import com.example.fantasygame.api.module.hero.context.CucumberHeroProfilContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.When;

import java.util.Map;

import static com.example.fantasygame.api.module.hero.helper.HeroProfileTestFixtures.createHeroProfileCommandFrom;
import static com.example.fantasygame.api.module.hero.helper.HeroProfileTestFixtures.createHeroProfileCommandWithName;

public class HeroProfilWhenSteps {
    private final CucumberHeroProfilContext ctx;

    public HeroProfilWhenSteps(CucumberHeroProfilContext context) {
        this.ctx = context;
    }

    @When("Le joueur crée le profil d'un héros avec :")
    public void leJoueurCreeLeProfilDUnHeroAvec(DataTable dataTable) {
        Map<String, String> row = dataTable.asMap(String.class, String.class);
        create(createHeroProfileCommandFrom(row, ctx.getPlayerId().value()));
    }

    @When("Le joueur crée un profil de héros nommé {string}")
    public void leJoueurCreeUnProfilDeHeroNomme(String name) {
        create(createHeroProfileCommandWithName(ctx.getPlayerId().value(), name));
    }

    private void create(CreateHeroProfileCommand command) {
        ctx.setLastCommand(command);
        ctx.execute(() -> ctx.setTargetHeroProfileId(ctx.getService().create(command)));
    }
}
