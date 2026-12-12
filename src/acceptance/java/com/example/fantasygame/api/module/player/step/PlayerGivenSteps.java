package com.example.fantasygame.api.module.player.step;

import com.example.fantasygame.api.module.player.context.CucumberPlayerContext;
import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import io.cucumber.java.en.Given;

import static com.example.fantasygame.api.module.player.helper.PlayerFixtures.aPlayer;
import static com.example.fantasygame.api.module.player.helper.PlayerFixtures.aPlayerWithEmail;

public class PlayerGivenSteps {
    private final CucumberPlayerContext ctx;
    public PlayerGivenSteps(CucumberPlayerContext ctx) {
        this.ctx = ctx;
    }

    @Given("Un compte joueur avec le pseudonyme {string} existe")
    public void CompteJoueurExiste(String username){
        ctx.prepare(() -> {
            ctx.getRepository().save(aPlayer(username));
            ctx.setUsername(Username.of(username));
        });
    }

    @Given("Un compte joueur avec le courriel {string} existe")
    public void unCompteJoueurAvecLeCourrielExiste(String email) {
        ctx.prepare(() -> {
            ctx.getRepository().save(aPlayerWithEmail(email));
            ctx.setEmail(Email.of(email));
        });
    }
}
