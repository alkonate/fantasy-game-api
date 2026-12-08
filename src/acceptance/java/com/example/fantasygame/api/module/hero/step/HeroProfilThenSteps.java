package com.example.fantasygame.api.module.hero.step;

import com.example.fantasygame.api.module.hero.context.CucumberHeroProfilContext;
import com.example.fantasygame.api.module.hero.model.Exception.HeroNameExistsException;
import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.shared.contracts.IntegrationEvent;
import com.example.fantasygame.api.shared.contracts.hero.HeroProfileCreatedIntegrationEvent;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;

import java.util.Map;

import static com.example.fantasygame.api.module.hero.helper.HeroProfileAssertions.assertProfileFields;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class HeroProfilThenSteps {

    private final CucumberHeroProfilContext ctx;
    public HeroProfilThenSteps(CucumberHeroProfilContext ctx) {
        this.ctx = ctx;
    }

    @And("Les autres services sont informés de {string}")
    public void lesAutresServicesSontInformesDe(String eventName) {
        switch (eventName) {
            case "HeroProfileCreated" -> {
                var payload = requireLastEvent(HeroProfileCreatedIntegrationEvent.class).payload();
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

        switch (errorName) {
            case "HeroNameExists" -> {
                var ex = requireExceptionType(caught, HeroNameExistsException.class);
                var heroProfile = loadTargetHeroProfile();
                assertEquals(
                        new HeroNameExistsException(heroProfile.name().value()),
                        ex,
                        "Not the expected HeroNameExistsException"
                );
            }
            default -> throw new IllegalArgumentException("Unknown refusal reason: " + errorName);
        }
    }

    @Then("Le profil du héros est enregistré avec:")
    public void leProfilDuHeroEstEnregistreAvec(DataTable dataTable) {
        Map<String, String> row = dataTable.asMap(String.class, String.class);
        HeroProfile profile = loadTargetHeroProfile();
        assertProfileFields(profile, row);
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
