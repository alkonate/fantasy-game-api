package com.example.fantasygame.api.module.lobby.step;

import com.example.fantasygame.api.module.lobby.context.LobbyCucumberContext;
import com.example.fantasygame.api.module.lobby.model.Error.LobbyFullException;
import com.example.fantasygame.api.module.lobby.model.Error.LobbyNotFoundException;
import com.example.fantasygame.api.module.lobby.model.Error.PlayerInLobbyOrMatchException;
import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.Error.LobbyNotOpenException;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyStatus;
import com.example.fantasygame.api.shared.contracts.IntegrationEvent;
import com.example.fantasygame.api.shared.contracts.lobby.LobbyOpenIntegrationEvent;
import com.example.fantasygame.api.shared.contracts.lobby.PlayerJoinedLobbyIntegrationEvent;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;

import static org.junit.jupiter.api.Assertions.*;

public class LobbyThenSteps {
    private static final int SOLO_PLAYER_COUNT = 1;

    private final LobbyCucumberContext ctx;

    public LobbyThenSteps(LobbyCucumberContext context) {
        this.ctx = context;
    }

    @Then("Le lobby est ouvert")
    public void lobbyEstOuvert() {
        Lobby lobby = loadTargetLobby();
        assertEquals(LobbyStatus.OPEN, lobby.getStatus(), "Expected lobby status to be OPEN");
    }

    @And("Le joueur est l'hôte et le seul joueur du lobby")
    public void leJoueurEstLHoteEtLeSeulJoueurDuLobby() {
        Lobby lobby = loadTargetLobby();
        assertEquals(ctx.getCurrentPlayerId(), lobby.getHostId(), "Unexpected lobby host");
        assertEquals(SOLO_PLAYER_COUNT, lobby.getPlayers().size(), "Expected exactly one player in lobby");
        assertTrue(lobby.hasPlayer(ctx.getCurrentPlayerId()), "Current player is not in lobby players list");
    }

    @Then("Le joueur fait partie des joueurs du lobby")
    public void leJoueurFaitPartieDesJoueursDuLobby() {
        Lobby lobby = loadTargetLobby();
        assertTrue(
                lobby.hasPlayer(ctx.getCurrentPlayerId()),
                "Expected player " + ctx.getCurrentPlayerId() + " to be a member of lobby " + ctx.getTargetLobbyId()
        );
    }

    @And("Les autres services sont informés de {string}")
    public void lesAutresServicesSontInformesDe(String eventName) {
        switch (eventName) {
            case "LobbyOpen" -> {
                var payload = requireLastEvent(LobbyOpenIntegrationEvent.class).payload();
                assertEquals(ctx.getTargetLobbyId().value(), payload.lobbyId(), "Unexpected lobbyId in LobbyOpen event");
            }
            case "PlayerJoinedLobby" -> {
                var payload = requireLastEvent(PlayerJoinedLobbyIntegrationEvent.class).payload();
                assertEquals(ctx.getTargetLobbyId().value(), payload.lobbyId(), "Unexpected lobbyId in PlayerJoinedLobby event");
                assertEquals(ctx.getCurrentPlayerId().value(), payload.playerId(), "Unexpected playerId in PlayerJoinedLobby event");
            }
            default -> throw new IllegalArgumentException("Unknown Event : " + eventName);
        }
    }

    @And("La demande est refusée car {string}")
    public void laDemandeEstRefuseeCar(String errorName) {
        var caught = ctx.getCaughtException()
                .orElseThrow(() -> new AssertionError("No caught exception"));

        switch (errorName) {
            case "PlayerInLobbyOrMatch" -> {
                var ex = requireExceptionType(caught, PlayerInLobbyOrMatchException.class);
                assertEquals(new PlayerInLobbyOrMatchException(ctx.getCurrentPlayerId()), ex, "Not the expected PlayerInMatchException");
            }
            case "LobbyNotOpen" -> {
                var ex = requireExceptionType(caught, LobbyNotOpenException.class);
                assertEquals(new LobbyNotOpenException(ctx.getTargetLobbyId()), ex, "Not the expected LobbyNotOpenException");
            }
            case "LobbyFull" -> {
                var ex = requireExceptionType(caught, LobbyFullException.class);
                assertEquals(new LobbyFullException(ctx.getTargetLobbyId()), ex, "Not the expected LobbyFullException");
            }
            case "LobbyNotFound" -> {
                var ex = requireExceptionType(caught, LobbyNotFoundException.class);
                assertEquals(
                        new LobbyNotFoundException(ctx.getTargetLobbyId()),
                        ex,
                        "Not the expected LobbyNotFoundException"
                );
            }
            default -> throw new IllegalArgumentException("Unknown refusal reason: " + errorName);
        }
    }

    private Lobby loadTargetLobby() {
        return ctx.getRepository()
                .findById(ctx.getTargetLobbyId())
                .orElseThrow(() -> new AssertionError("Lobby not found: " + ctx.getTargetLobbyId()));
    }

    private <P, T extends IntegrationEvent<P>> T requireLastEvent(Class<T> eventType) {
        T event = ctx.getBus()
                .getLastEventAs(eventType)
                .orElseThrow(() -> new AssertionError("No " + eventType.getSimpleName() + " was published"));

        assertNotNull(event.payload(), "Event payload is null for " + eventType.getSimpleName());
        return event;
    }


    private static <T extends RuntimeException> T requireExceptionType(Exception caught, Class<T> expectedType) {
        if (!expectedType.isInstance(caught)) {
            throw new AssertionError(
                    "Expected " + expectedType.getSimpleName() + " but got " + caught.getClass().getSimpleName()
                            + " (" + caught.getMessage() + ")"
            );
        }
        return expectedType.cast(caught);
    }
}