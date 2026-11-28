package com.example.fantasygame.api.module.lobby.step;

import com.example.fantasygame.api.module.lobby.context.LobbyCucumberContext;
import com.example.fantasygame.api.module.lobby.model.exception.PlayerAlreadyInLobbyException;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyStatus;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;

import static org.junit.jupiter.api.Assertions.*;

public class LobbyThenSteps {

    private final LobbyCucumberContext ctx;

    public LobbyThenSteps(LobbyCucumberContext context) {
        ctx = context;
    }

    @Then("Le lobby est ouvert")
    public void LobbyEstOuvert() {
        var lobby = ctx.getRepository().getLobby(ctx.getCurrentLobbyId());
        assertEquals(LobbyStatus.OPEN, lobby.getStatus(), "Lobby not open");
    }

    @And("Je suis l'hôte et le seul joueur du lobby")
    public void jeSuisLHoteEtLeSeulJoueurDuLobby() {
        var lobby = ctx.getRepository().getLobby(ctx.getCurrentLobbyId());
        assertEquals(ctx.getCurrentPlayerId(),lobby.getHostId(),"not the expected host");
        assertEquals(1,lobby.getPlayers().size(),"not the expected number of players");
        assertEquals(ctx.getSnapshot().lobbyCount() + 1,ctx.getRepository().count(),"not the expected number of lobbies");
    }

    @And("Un événement {string} est publié")
    public void unEvenementEstPublie(String eventType) {
        assertEquals(ctx.getSnapshot().eventCount() + 1, ctx.getBus().count(),"not the expected number of events");
        assertTrue((ctx.getBus().getLastEvent().getEventType().contains(eventType)),"not the expected event type");
    }

    @Then("Le lobby n'est pas ouvert")
    public void leLobbyNEstPasOuvert() {
        assertEquals(ctx.getSnapshot().lobbyCount(),ctx.getRepository().count(),"not the expected number of lobbies");
    }

    @Then("Aucun événement n'est publié")
    public void aucunEvenementNestPublie() {
        assertEquals(ctx.getSnapshot().eventCount(),ctx.getBus().count(),"not the expected number of events");
    }

    @And("Une erreur de joueur déjà dans un lobby est levée")
    public void uneErreurDeJoueurDejaDansUnLobbyEstLevee() {
        ctx.getCaughtExceptionAs(PlayerAlreadyInLobbyException.class)
                .orElseThrow(() -> new AssertionError(
                        "Expected PlayerAlreadyInLobbyException to be thrown"
                ));
    }
}
