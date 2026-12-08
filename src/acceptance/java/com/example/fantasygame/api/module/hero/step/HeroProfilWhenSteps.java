package com.example.fantasygame.api.module.hero.step;

import com.example.fantasygame.api.module.hero.context.CucumberHeroProfilContext;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.When;

import javax.xml.crypto.Data;
import java.util.Map;

import static com.example.fantasygame.api.module.hero.helper.HeroProfileTestFixtures.createHeroProfileCommandFrom;
import static com.example.fantasygame.api.module.hero.helper.HeroProfileTestFixtures.createHeroProfileCommandWithName;

public class HeroProfilWhenSteps {
    private final CucumberHeroProfilContext ctx;

    public HeroProfilWhenSteps(CucumberHeroProfilContext context) {
        this.ctx = context;
    }

    @When("Le joueur demande à créer un profil de héros avec :")
    public void JoueurDemandeCreeProfilHero(DataTable dataTable) {
        Map<String, String> row = dataTable.asMap(String.class, String.class);
        ctx.execute(() -> {
            var command = createHeroProfileCommandFrom(row, ctx.getPlayerId().value());
            var createdId = ctx.getService().create(command);
            ctx.setTargetHeroProfileId(createdId);
        });
    }

    @When("Le joueur demande à créer un profil de héros avec le même nom")
    public void leJoueurDemandeACreerUnProfilDeHeroAvecLeMemeNom() {
        var existingProfile = ctx.getRepository()
                .findById(ctx.getTargetHeroProfileId())
                .orElseThrow(() -> new AssertionError("No existing hero profile found in context"));
        ctx.execute(() -> {
            var command = createHeroProfileCommandWithName(
                    ctx.getPlayerId().value(),
                    existingProfile.name().value()
            );
            ctx.getService().create(command);
        });
    }
}
