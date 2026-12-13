package com.example.fantasygame.api.module.player.step;

import com.example.fantasygame.api.module.player.application.CreatePlayerAccountCommand;
import com.example.fantasygame.api.module.player.context.CucumberPlayerContext;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.When;

import java.util.Map;

import static com.example.fantasygame.api.module.player.helper.PlayerDataTableParser.requireField;
import static com.example.fantasygame.api.module.player.helper.PlayerFixtures.createPlayerAccountCmd;
import static com.example.fantasygame.api.module.player.helper.PlayerFixtures.createPlayerAccountCmdWithEmail;
import static com.example.fantasygame.api.module.player.helper.PlayerFixtures.loginPlayerCmd;

public class PlayerWhenSteps {
    private final CucumberPlayerContext ctx;
    public PlayerWhenSteps(CucumberPlayerContext ctx) {
        this.ctx = ctx;
    }
    @When("Un visiteur demande à créer un compte joueur avec :")
    public void VisiteurDemandeCreerCompteJoueur(DataTable dataTable) {
        Map<String, String> row = dataTable.asMaps(String.class, String.class).getFirst();

        String username = requireField(row, "username");
        String email = requireField(row, "email");
        String plainPassword = requireField(row, "password");

        ctx.execute(() -> {
            var command = createPlayerAccountCmd(username, email, plainPassword);
            var createdId = ctx.getService().create(command);
            ctx.setTargetPlayerId(createdId);
            ctx.setPlainPassword(PlainPassword.of(plainPassword));
        });
    }

    @When("Un visiteur demande à créer un compte joueur avec le pseudonyme {string}")
    public void unVisiteurDemandeACreerUnCompteJoueurAvecLePseudonyme(String username) {
        ctx.execute(() -> {
            var command = createPlayerAccountCmd(username);
            ctx.getService().create(command);
        });
    }

    @When("Un visiteur demande à créer un compte joueur avec le courriel {string}")
    public void unVisiteurDemandeACreerUnCompteJoueurAvecLeCourriel(String email) {
        ctx.execute(() -> {
            var command = createPlayerAccountCmd("test", email, "secret123!");
            ctx.getService().create(command);
        });
    }

    @When("Le joueur tente de se connecter avec :")
    public void leJoueurTenteDeSeConnecterAvec(DataTable dataTable) {
        Map<String, String> row = dataTable.asMaps(String.class, String.class).getFirst();
        String email = requireField(row, "email");
        String plainPassword = requireField(row, "password");

        ctx.execute(() -> ctx.setTargetPlayerId(
                ctx.getService().login(loginPlayerCmd(email, plainPassword))));
    }
}
