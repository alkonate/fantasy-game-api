package com.example.fantasygame.api.module.player.step;

import com.example.fantasygame.api.module.player.application.PlayerProfileView;
import com.example.fantasygame.api.module.player.context.CucumberPlayerContext;
import com.example.fantasygame.api.module.player.model.exception.EmailAlreadyExistsException;
import com.example.fantasygame.api.module.player.model.exception.InvalidCredentialsException;
import com.example.fantasygame.api.module.player.model.exception.ProfileAccessDeniedException;
import com.example.fantasygame.api.module.player.model.exception.UsernameAlreadyExistsException;
import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import com.example.fantasygame.api.shared.contracts.IntegrationEvent;
import com.example.fantasygame.api.shared.contracts.player.PlayerCreatedEvent;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;

import static com.example.fantasygame.api.module.player.helper.PlayerDataTableParser.requireField;
import static org.junit.jupiter.api.Assertions.*;

public class PlayerThenSteps {
    private final CucumberPlayerContext ctx;
    public PlayerThenSteps(CucumberPlayerContext ctx) {
        this.ctx = ctx;
    }

    @Then("Le compte joueur est créé avec :")
    public void CompteJoueurCree(DataTable dataTable) {
        ctx.getCaughtException().ifPresent(ex -> {
            throw new AssertionError("Expected player creation to succeed, but failed with: " + ex.getMessage(), ex);
        });

        Map<String, String> expectedRow = dataTable.asMaps(String.class, String.class).getFirst();

        Player createdPlayer = ctx.getRepository()
                .findById(ctx.getTargetPlayerId())
                .orElseThrow(() -> new AssertionError("No player found in repository for id: " + ctx.getTargetPlayerId()));

        assertEquals(new Username(requireField(expectedRow, "username")), createdPlayer.username());
        assertEquals(new Email(requireField(expectedRow, "email")), createdPlayer.email());
    }

    @And("Le mot de passe est protégé")
    public void leMotDePasseEstProtege() {
        Player createdPlayer = ctx.getRepository()
                .findById(ctx.getTargetPlayerId())
                .orElseThrow(() -> new AssertionError("No player found in repository for id: " + ctx.getTargetPlayerId()));

        assertTrue(ctx.getPasswordHasher().verify(ctx.getPlainPassword(), createdPlayer.password()), "Password verification failed");
    }

    @And("Les autres services sont informés de {string}")
    public void lesAutresServicesSontInformesDe(String eventName) {
        switch (eventName) {
            case "PlayerCreated" -> {
                var event = requireLastEvent(PlayerCreatedEvent.class);
                assertEquals(eventName, event.eventType(), "Unexpected eventType in PlayerCreated event");
                var payload = event.payload();
                assertEquals(ctx.getTargetPlayerId().value(), payload.playerId(), "Unexpected playerId in playerCreated event");
            }
            default -> throw new IllegalArgumentException("Unknown Event : " + eventName);
        }
    }

    @Then("La demande est refusée car {string}")
    public void LaDemandeEstRefusaCar(String exceptionType) {
        var caught = ctx.getCaughtException()
                .orElseThrow(() -> new AssertionError("No caught exception"));

        switch (exceptionType) {
            case "UsernameAlreadyExists" -> {
                var ex = requireExceptionType(caught, UsernameAlreadyExistsException.class);
                assertEquals(new UsernameAlreadyExistsException(ctx.getUsername().toString()).getMessage().toLowerCase(Locale.ROOT), ex.getMessage().toLowerCase(Locale.ROOT), "Not the expected UsernameAlreadyExistsException");
            }
            case "EmailAlreadyExists" -> {
                var ex = requireExceptionType(caught, EmailAlreadyExistsException.class);
                assertEquals(new EmailAlreadyExistsException(ctx.getEmail().toString()).getMessage().toLowerCase(Locale.ROOT), ex.getMessage().toLowerCase(Locale.ROOT), "Not the expected EmailAlreadyExistsException");
            }
            case "ProfileAccessDenied" -> {
                var ex = requireExceptionType(caught, ProfileAccessDeniedException.class);
                assertEquals(ProfileAccessDeniedException.MESSAGE, ex.getMessage());
                assertNull(ctx.getProfileView(), "No profile must be returned");
            }
            default -> throw new IllegalArgumentException("Unknown refusal: " + exceptionType);
        }
    }

    @Then("Le joueur {string} est connecté")
    public void leJoueurEstConnecte(String username) {
        ctx.getCaughtException().ifPresent(ex -> {
            throw new AssertionError("Expected login to succeed, but failed with: " + ex.getMessage(), ex);
        });

        Player expected = ctx.getRepository()
                .findByUsername(Username.of(username))
                .orElseThrow(() -> new AssertionError("No player found in repository for username: " + username));

        assertEquals(expected.id(), ctx.getTargetPlayerId(), "Login returned another player's id");
    }

    @Then("La connexion échoue avec l'erreur d'identifiants invalides")
    public void laConnexionEchoueAvecLErreurDIdentifiantsInvalides() {
        var caught = ctx.getCaughtException()
                .orElseThrow(() -> new AssertionError("Expected login to fail, but it succeeded"));

        var ex = requireExceptionType(caught, InvalidCredentialsException.class);
        assertEquals(InvalidCredentialsException.MESSAGE, ex.getMessage());
        assertNull(ctx.getTargetPlayerId(), "No player must be authenticated");
    }

    @Then("Le profil affiché est :")
    public void leProfilAfficheEst(DataTable dataTable) {
        PlayerProfileView view = requireProfileView();
        Map<String, String> expectedRow = dataTable.asMaps(String.class, String.class).getFirst();

        assertEquals(ctx.getTargetPlayerId().value(), view.playerId(), "Profile of another player returned");
        assertEquals(requireField(expectedRow, "username"), view.username());
        assertEquals(requireField(expectedRow, "email"), view.email());
    }

    @And("Le mot de passe n'est pas renvoyé")
    public void leMotDePasseNEstPasRenvoye() {
        PlayerProfileView view = requireProfileView();
        String hashed = ctx.getRepository().findById(ctx.getTargetPlayerId())
                .orElseThrow(() -> new AssertionError("No player found in repository for id: " + ctx.getTargetPlayerId()))
                .password().hashed();

        assertTrue(Arrays.stream(PlayerProfileView.class.getRecordComponents())
                        .noneMatch(component -> component.getName().toLowerCase(Locale.ROOT).contains("password")),
                "The profile must not have a password field");
        assertFalse(view.toString().contains(hashed), "The profile must not contain the password hash");
    }

    private PlayerProfileView requireProfileView() {
        ctx.getCaughtException().ifPresent(ex -> {
            throw new AssertionError("Expected profile to be returned, but failed with: " + ex.getMessage(), ex);
        });
        return ctx.getProfileView();
    }

    private <P, T extends IntegrationEvent<P>> T requireLastEvent(Class<T> eventType) {
        T event = ctx.getEventBus()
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
