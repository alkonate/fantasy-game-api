package com.example.fantasygame.api.module.hero.step;

import com.example.fantasygame.api.module.hero.context.CucumberHeroProfilContext;
import com.example.fantasygame.api.module.hero.application.HeroProfileSummary;
import com.example.fantasygame.api.module.hero.model.exception.HeroListAccessDeniedException;
import com.example.fantasygame.api.module.hero.model.exception.HeroNameExistsException;
import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.shared.contracts.IntegrationEvent;
import com.example.fantasygame.api.shared.contracts.hero.HeroProfileCreatedEvent;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;

import java.util.List;
import java.util.Map;

import static com.example.fantasygame.api.module.hero.helper.HeroProfileAssertions.assertProfileFields;
import static com.example.fantasygame.api.module.hero.helper.HeroProfileAssertions.assertSummaries;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HeroProfilThenSteps {

    private final CucumberHeroProfilContext ctx;
    public HeroProfilThenSteps(CucumberHeroProfilContext ctx) {
        this.ctx = ctx;
    }

    @And("Les autres services sont informés de {string}")
    public void lesAutresServicesSontInformesDe(String eventName) {
        switch (eventName) {
            case "HeroProfileCreated" -> {
                var payload = requireLastEvent(HeroProfileCreatedEvent.class).payload();
                assertEquals(
                        ctx.getTargetHeroProfileId().value(),
                        payload.heroProfilId(),
                        "Unexpected heroProfileId in HeroProfileCreated event"
                );
                assertEquals(
                        ctx.getPlayerId().value(),
                        payload.playerId(),
                        "Unexpected playerId in HeroProfileCreated event"
                );
            }
            default -> throw new IllegalArgumentException("Unknown Event : " + eventName);
        }
    }

    @Then("La demande est refusée car {string}")
    public void laDemandeEstRefuseeCar(String errorName) {
        var caught = ctx.getCaughtException()
                .orElseThrow(() -> new AssertionError("No caught exception"));
        var command = ctx.getLastCommand();

        switch (errorName) {
            case "HeroNameExists" -> assertEquals(
                    new HeroNameExistsException(command.name().strip()),
                    requireExceptionType(caught, HeroNameExistsException.class),
                    "Not the expected HeroNameExistsException"
            );
            case "HeroListAccessDenied" -> requireExceptionType(caught, HeroListAccessDeniedException.class);
            default -> throw new IllegalArgumentException("Unknown refusal reason: " + errorName);
        }

        // A refused creation creates no hero and informs no one
        assertEquals(ctx.getHeroCountBeforeExecute(), ctx.getRepository().count(), "A hero profile was created");
        assertEquals(0, ctx.getBus().count(), "An event was published");
    }

    @Then("Le profil du héros est créé pour le joueur")
    public void leProfilDuHerosEstCreePourLeJoueur() {
        ctx.getCaughtException().ifPresent(ex -> {
            throw new AssertionError("Unexpected refusal: " + ex.getMessage(), ex);
        });
        assertEquals(ctx.getPlayerId(), loadTargetHeroProfile().playerId(), "The hero profile does not belong to the player");
    }

    @Then("Le profil du héros est enregistré avec:")
    public void leProfilDuHeroEstEnregistreAvec(DataTable dataTable) {
        Map<String, String> row = dataTable.asMap(String.class, String.class);
        HeroProfile profile = loadTargetHeroProfile();
        assertProfileFields(profile, row);
    }

    @Then("La liste des profils de héros retournée est :")
    public void laListeDesProfilsDeHerosRetourneeEst(DataTable dataTable) {
        assertSummaries(dataTable.asMaps(String.class, String.class), requireHeroProfileList());
    }

    @Then("La liste des profils de héros retournée est vide")
    public void laListeDesProfilsDeHerosRetourneeEstVide() {
        List<HeroProfileSummary> list = requireHeroProfileList();
        assertTrue(list.isEmpty(), "Expected an empty list but got " + list);
    }

    private List<HeroProfileSummary> requireHeroProfileList() {
        ctx.getCaughtException().ifPresent(ex -> {
            throw new AssertionError("Unexpected refusal: " + ex.getMessage(), ex);
        });
        assertNotNull(ctx.getHeroProfileList(), "No hero profile list was returned");
        return ctx.getHeroProfileList();
    }

    private HeroProfile loadTargetHeroProfile() {
        assertNotNull(ctx.getTargetHeroProfileId(), "Target heroProfileId was not set in context");
        return ctx.getRepository()
                .findById(ctx.getTargetHeroProfileId())
                .orElseThrow(() -> new AssertionError(
                        "Hero profile not found for id: " + ctx.getTargetHeroProfileId()
                ));
    }

    private <P, T extends IntegrationEvent<P>> T requireLastEvent(Class<T> eventType) {
        T event = ctx.getBus()
                .getLastEventAs(eventType)
                .orElseThrow(() -> new AssertionError("No " + eventType.getSimpleName() + " was published"));

        assertNotNull(event.payload(), "Event payload is null for " + eventType.getSimpleName());
        return event;
    }

    private static <T extends RuntimeException> T requireExceptionType(RuntimeException caught, Class<T> expectedType) {
        if (!expectedType.isInstance(caught)) {
            throw new AssertionError(
                    "Expected " + expectedType.getSimpleName() + " but got " + caught.getClass().getSimpleName()
                            + " (" + caught.getMessage() + ")"
            );
        }
        return expectedType.cast(caught);
    }
}
