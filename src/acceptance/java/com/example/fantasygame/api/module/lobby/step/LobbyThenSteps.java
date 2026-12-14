package com.example.fantasygame.api.module.lobby.step;

import com.example.fantasygame.api.module.lobby.context.LobbyCucumberContext;
import com.example.fantasygame.api.module.lobby.model.entity.Player;
import com.example.fantasygame.api.module.lobby.model.exception.HeroNotChosenException;
import com.example.fantasygame.api.module.lobby.model.exception.HeroNotFoundException;
import com.example.fantasygame.api.module.lobby.model.exception.NotLobbyHostException;
import com.example.fantasygame.api.module.lobby.model.exception.LobbyFullException;
import com.example.fantasygame.api.module.lobby.model.exception.PlayerNotInLobbyException;
import com.example.fantasygame.api.module.lobby.model.exception.LobbyNotFoundException;
import com.example.fantasygame.api.module.lobby.model.exception.PlayerInLobbyOrMatchException;
import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.exception.LobbyNotOpenException;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyStatus;
import com.example.fantasygame.api.shared.contracts.IntegrationEvent;
import com.example.fantasygame.api.shared.contracts.lobby.HeroChosenInLobbyEvent;
import com.example.fantasygame.api.shared.contracts.lobby.LobbyLockedEvent;
import com.example.fantasygame.api.shared.contracts.lobby.LobbyOpenEvent;
import com.example.fantasygame.api.shared.contracts.lobby.PlayerJoinedLobbyEvent;
import com.example.fantasygame.api.module.lobby.application.LobbyDetails;
import com.example.fantasygame.api.module.lobby.application.LobbySummary;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.example.fantasygame.api.module.lobby.helper.LobbyDataTableParser.requireField;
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

    @Then("Le lobby est verrouillé")
    public void lobbyEstVerrouille() {
        ctx.getCaughtException().ifPresent(ex -> {
            throw new AssertionError("Unexpected refusal: " + ex.getMessage(), ex);
        });
        assertEquals(LobbyStatus.LOCKED, loadTargetLobby().getStatus(), "Expected lobby status to be LOCKED");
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
                var payload = requireLastEvent(LobbyOpenEvent.class).payload();
                assertEquals(ctx.getTargetLobbyId().value(), payload.lobbyId(), "Unexpected lobbyId in LobbyOpen event");
            }
            case "PlayerJoinedLobby" -> {
                var payload = requireLastEvent(PlayerJoinedLobbyEvent.class).payload();
                assertEquals(ctx.getTargetLobbyId().value(), payload.lobbyId(), "Unexpected lobbyId in PlayerJoinedLobby event");
                assertEquals(ctx.getCurrentPlayerId().value(), payload.playerId(), "Unexpected playerId in PlayerJoinedLobby event");
            }
            case "HeroChosenInLobby" -> {
                var payload = requireLastEvent(HeroChosenInLobbyEvent.class).payload();
                assertEquals(ctx.getTargetLobbyId().value(), payload.lobbyId(), "Unexpected lobbyId in HeroChosenInLobby event");
                assertEquals(ctx.getCurrentPlayerId().value(), payload.playerId(), "Unexpected playerId in HeroChosenInLobby event");
            }
            case "LobbyLocked" -> {
                var payload = requireLastEvent(LobbyLockedEvent.class).payload();
                assertEquals(ctx.getTargetLobbyId().value(), payload.lobbyId(), "Unexpected lobbyId in LobbyLocked event");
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
            case "HeroNotFound" -> {
                var ex = requireExceptionType(caught, HeroNotFoundException.class);
                assertEquals(new HeroNotFoundException(ctx.getTargetHeroId()), ex, "Not the expected HeroNotFoundException");
            }
            case "PlayerNotInLobby" -> {
                var ex = requireExceptionType(caught, PlayerNotInLobbyException.class);
                assertEquals(
                        new PlayerNotInLobbyException(ctx.getTargetLobbyId(), ctx.getCurrentPlayerId()),
                        ex,
                        "Not the expected PlayerNotInLobbyException"
                );
            }
            case "NotLobbyHost" -> {
                var ex = requireExceptionType(caught, NotLobbyHostException.class);
                assertEquals(
                        new NotLobbyHostException(ctx.getTargetLobbyId(), ctx.getCurrentPlayerId()),
                        ex,
                        "Not the expected NotLobbyHostException"
                );
            }
            case "HeroNotChosen" -> {
                var ex = requireExceptionType(caught, HeroNotChosenException.class);
                assertEquals(new HeroNotChosenException(ctx.getTargetLobbyId()), ex, "Not the expected HeroNotChosenException");
            }
            default -> throw new IllegalArgumentException("Unknown refusal reason: " + errorName);
        }
    }

    @Then("Le joueur a dans le lobby :")
    public void leJoueurADansLeLobby(DataTable dataTable) {
        ctx.getCaughtException().ifPresent(ex -> {
            throw new AssertionError("Unexpected refusal: " + ex.getMessage(), ex);
        });
        Map<String, String> expected = dataTable.asMap(String.class, String.class);
        Player member = loadTargetLobby().getPlayers().stream()
                .filter(player -> player.getId().equals(ctx.getCurrentPlayerId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Player is not in the lobby"));
        assertEquals(
                ctx.heroIdFor(requireField(expected, "selectedHero")),
                member.getSelectedHero().orElseThrow(() -> new AssertionError("No hero chosen")),
                "Unexpected selected hero"
        );
    }

    @Then("La liste des lobbys retournée est :")
    public void laListeDesLobbysRetourneeEst(DataTable dataTable) {
        List<ListedLobby> expected = dataTable.asMaps(String.class, String.class).stream()
                .map(row -> new ListedLobby(
                        ctx.playerIdFor(requireField(row, "host")).value(),
                        Integer.parseInt(requireField(row, "playerCount")),
                        Integer.parseInt(requireField(row, "maxPlayers"))))
                .toList();
        List<ListedLobby> actual = requireLobbyList().stream()
                .map(summary -> new ListedLobby(summary.hostId(), summary.playerCount(), summary.maxPlayers()))
                .toList();
        // The order of the list is not specified: compare without it.
        assertEquals(sortedByHost(expected), sortedByHost(actual), "Unexpected open lobbies");
    }

    @Then("La liste des lobbys retournée est vide")
    public void laListeDesLobbysRetourneeEstVide() {
        List<LobbySummary> list = requireLobbyList();
        assertTrue(list.isEmpty(), "Expected an empty list but got " + list);
    }

    @Then("Le détail du lobby retourné est :")
    public void leDetailDuLobbyRetourneEst(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        assertEquals(1, rows.size(), "Expected exactly one row describing the lobby");
        Map<String, String> expected = rows.get(0);
        LobbyDetails details = requireLobbyDetails();
        assertEquals(ctx.getTargetLobbyId().value(), details.lobbyId(), "Unexpected lobby id");
        assertEquals(ctx.playerIdFor(requireField(expected, "host")).value(), details.hostId(), "Unexpected host");
        assertEquals(requireField(expected, "status"), details.status(), "Unexpected status");
    }

    @Then("Les membres du lobby retournés sont :")
    public void lesMembresDuLobbyRetournesSont(DataTable dataTable) {
        List<LobbyDetails.Member> expected = dataTable.asMaps(String.class, String.class).stream()
                .map(row -> {
                    String heroName = row.get("selectedHero");
                    return new LobbyDetails.Member(
                            ctx.playerIdFor(requireField(row, "player")).value(),
                            heroName == null || heroName.isBlank() ? null : ctx.heroIdFor(heroName.trim()).value());
                })
                .toList();
        // The order of the members is not specified: compare without it.
        assertEquals(sortedByPlayer(expected), sortedByPlayer(requireLobbyDetails().members()), "Unexpected lobby members");
    }

    private static List<LobbyDetails.Member> sortedByPlayer(List<LobbyDetails.Member> members) {
        return members.stream().sorted(Comparator.comparing(LobbyDetails.Member::playerId)).toList();
    }

    private LobbyDetails requireLobbyDetails() {
        ctx.getCaughtException().ifPresent(ex -> {
            throw new AssertionError("Unexpected refusal: " + ex.getMessage(), ex);
        });
        assertInstanceOf(LobbyDetails.class, ctx.getLastResult(), "No lobby details were returned");
        return (LobbyDetails) ctx.getLastResult();
    }

    /** What a scenario shows of a listed lobby (the generated lobby id is hidden). */
    private record ListedLobby(UUID hostId, int playerCount, int maxPlayers) {
    }

    private static List<ListedLobby> sortedByHost(List<ListedLobby> lobbies) {
        return lobbies.stream().sorted(Comparator.comparing(ListedLobby::hostId)).toList();
    }

    @SuppressWarnings("unchecked")
    private List<LobbySummary> requireLobbyList() {
        ctx.getCaughtException().ifPresent(ex -> {
            throw new AssertionError("Unexpected refusal: " + ex.getMessage(), ex);
        });
        assertNotNull(ctx.getLastResult(), "No lobby list was returned");
        return (List<LobbySummary>) ctx.getLastResult();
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