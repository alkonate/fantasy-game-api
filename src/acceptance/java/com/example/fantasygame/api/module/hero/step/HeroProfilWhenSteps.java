package com.example.fantasygame.api.module.hero.step;

import com.example.fantasygame.api.module.hero.application.CreateHeroProfileCommand;
import com.example.fantasygame.api.module.hero.application.ListHeroProfilesCommand;
import com.example.fantasygame.api.module.hero.context.CucumberHeroProfilContext;
import com.example.fantasygame.api.module.hero.model.valueobject.PlayerId;
import com.example.fantasygame.api.module.hero.model.valueobject.HeroProfileId;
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

    @When("Le joueur liste ses profils de héros")
    public void leJoueurListeSesProfilsDeHeros() {
        list(new ListHeroProfilesCommand(ctx.getPlayerId().value(), ctx.getPlayerId().value()));
    }

    @When("Le joueur liste les profils de héros d'un autre joueur")
    public void leJoueurListeLesProfilsDeHerosDUnAutreJoueur() {
        list(new ListHeroProfilesCommand(ctx.getPlayerId().value(), PlayerId.generate().value()));
    }

    private void list(ListHeroProfilesCommand command) {
        ctx.execute(() -> ctx.setHeroProfileList(ctx.getService().list(command)));
    }

    private void create(CreateHeroProfileCommand command) {
        ctx.setLastCommand(command);
        ctx.execute(() -> ctx.setTargetHeroProfileId(new HeroProfileId(ctx.getService().create(command).id())));
    }
}
