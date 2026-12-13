package com.example.fantasygame.api.module.lobby.step;

import com.example.fantasygame.api.module.lobby.application.ChooseHeroCommand;
import com.example.fantasygame.api.module.lobby.application.JoinLobbyCommand;
import com.example.fantasygame.api.module.lobby.application.OpenLobbyCommand;
import com.example.fantasygame.api.module.lobby.context.LobbyCucumberContext;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import io.cucumber.java.en.When;

import java.util.Objects;

public class LobbyWhenSteps {
    private final LobbyCucumberContext ctx;

    public LobbyWhenSteps(LobbyCucumberContext lobbyCucumberContext) {
        this.ctx = lobbyCucumberContext;
    }

    @When("Le joueur demande l'ouverture d'un lobby")
    public void jOuvreUnLobby() {
        ctx.execute(() -> {
            var cmd = new OpenLobbyCommand(ctx.getCurrentPlayerId().value());
            var id = ctx.getLobbyService().open(cmd);
            ctx.setTargetLobbyId(id);
            return id;
        });
    }

    @When("Le joueur demande à rejoindre ce lobby")
    public void leJoueurDemandeARejoindreCeLobby() {
        LobbyId targetLobbyId = Objects.requireNonNull(
                ctx.getTargetLobbyId(),
                "targetLobbyId must be set before joining a lobby"
        );
        ctx.execute(() -> {
            var cmd =  new JoinLobbyCommand(targetLobbyId.value(), ctx.getCurrentPlayerId().value());
            ctx.getLobbyService().join(cmd);
        });
    }

    @When("Le joueur liste les lobbys ouverts")
    public void leJoueurListeLesLobbysOuverts() {
        ctx.execute(() -> ctx.getLobbyService().listOpen());
    }

    @When("Le joueur choisit le profil de héros {string} dans le lobby")
    public void leJoueurChoisitLeProfilDeHeros(String heroName) {
        LobbyId targetLobbyId = Objects.requireNonNull(
                ctx.getTargetLobbyId(),
                "targetLobbyId must be set before choosing a hero"
        );
        ctx.setTargetHeroId(ctx.heroIdFor(heroName));
        ctx.execute(() -> ctx.getLobbyService().chooseHero(new ChooseHeroCommand(
                targetLobbyId.value(),
                ctx.getCurrentPlayerId().value(),
                ctx.getTargetHeroId().value())));
    }
}
