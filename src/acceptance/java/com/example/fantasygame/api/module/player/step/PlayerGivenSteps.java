package com.example.fantasygame.api.module.player.step;

import com.example.fantasygame.api.module.player.context.CucumberPlayerContext;
import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;

import java.util.Map;

import static com.example.fantasygame.api.module.player.helper.PlayerDataTableParser.requireField;
import static com.example.fantasygame.api.module.player.helper.PlayerFixtures.DEFAULT_PLAIN_PASSWORD;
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

    @Given("Un joueur existe avec :")
    public void unJoueurExisteAvec(DataTable dataTable) {
        Map<String, String> row = dataTable.asMaps(String.class, String.class).getFirst();
        String username = requireField(row, "username");
        String email = requireField(row, "email");
        PlainPassword plainPassword = PlainPassword.of(requireField(row, "password"));

        ctx.prepare(() -> ctx.getRepository().save(
                aPlayer(username, email, ctx.getPasswordHasher().hash(plainPassword))));
    }

    @Given("Les joueurs existent avec:")
    public void lesJoueursExistentAvec(DataTable dataTable) {
        PlainPassword plainPassword = PlainPassword.of(DEFAULT_PLAIN_PASSWORD);
        for (Map<String, String> row : dataTable.asMaps(String.class, String.class)) {
            String username = requireField(row, "username");
            String email = requireField(row, "email");
            ctx.prepare(() -> ctx.getRepository().save(
                    aPlayer(username, email, ctx.getPasswordHasher().hash(plainPassword))));
        }
    }
}
