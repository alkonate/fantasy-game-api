package com.example.fantasygame.api.module.hero.infrastructure.web;

import com.example.fantasygame.api.shared.web.ApiTestClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static com.example.fantasygame.api.shared.web.ApiTestClient.createHeroBody;
import static com.example.fantasygame.api.shared.web.ApiTestClient.uniqueHeroName;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HeroControllerTest {

    @Autowired
    private MockMvc mvc;

    private ApiTestClient api() {
        return new ApiTestClient(mvc);
    }

    private ResultActions createHero(ApiTestClient.LoggedPlayer owner, String body) throws Exception {
        return mvc.perform(post("/heroes").header("Authorization", owner.bearer())
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void shouldReturnTheHeroSheet_whenHeroIsCreated() throws Exception {
        var player = api().newLoggedPlayer();
        String name = uniqueHeroName();

        // Dwarf warrior of the example sheet: chosen STR 15 and CON 14, then +1 STR and +2 CON from the species.
        createHero(player, createHeroBody(name, "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/heroes/[0-9a-f-]{36}")))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.playerId").value(player.id().toString()))
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.species").value("DWARF"))
                .andExpect(jsonPath("$.heroClass").value("WARRIOR"))
                .andExpect(jsonPath("$.level").value(1))
                .andExpect(jsonPath("$.experience").value(0))
                .andExpect(jsonPath("$.abilities.strength.score").value(16))
                .andExpect(jsonPath("$.abilities.strength.modifier").value(3))
                .andExpect(jsonPath("$.abilities.constitution.score").value(16))
                .andExpect(jsonPath("$.abilities.intelligence.modifier").value(-1))
                .andExpect(jsonPath("$.hitPoints.current").value(15))
                .andExpect(jsonPath("$.hitPoints.max").value(15))
                .andExpect(jsonPath("$.weapon.id").value("longsword"))
                .andExpect(jsonPath("$.weapon.name").value("Épée longue"))
                .andExpect(jsonPath("$.armor.id").value("chain-mail"))
                .andExpect(jsonPath("$.armor.name").value("Armure de mailles"))
                .andExpect(jsonPath("$.inventory", hasSize(2)));
    }

    @Test
    void shouldReturnANullArmor_whenHeroStartsWithoutArmor() throws Exception {
        createHero(api().newLoggedPlayer(), createHeroBody(uniqueHeroName(), "HUMAN", "MAGE", 10, 10, 10, 15, 10, 10))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.weapon.id").value("staff"))
                .andExpect(jsonPath("$.armor").value(nullValue()))
                .andExpect(jsonPath("$.inventory", hasSize(1)));
    }

    @Test
    void shouldKeepTheNameWithoutSurroundingSpaces_whenNameHasThem() throws Exception {
        String name = uniqueHeroName();

        createHero(api().newLoggedPlayer(), createHeroBody(" " + name + " ", "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name));
    }

    @Test
    void shouldRefuseWithConflict_whenHeroNameIsTaken() throws Exception {
        String name = uniqueHeroName();
        createHero(api().newLoggedPlayer(), createHeroBody(name, "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10))
                .andExpect(status().isCreated());

        createHero(api().newLoggedPlayer(), createHeroBody(name.toUpperCase(), "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("HERO_NAME_TAKEN"));
    }

    @Test
    void shouldRefuseAsUnprocessable_whenNameIsInvalid() throws Exception {
        createHero(api().newLoggedPlayer(), createHeroBody("T", "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("INVALID_HERO_NAME"));
    }

    @Test
    void shouldRefuseAsUnprocessable_whenAnAbilityScoreIsOutOfRange() throws Exception {
        createHero(api().newLoggedPlayer(), createHeroBody(uniqueHeroName(), "HUMAN", "WARRIOR", 19, 10, 10, 10, 10, 10))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("INVALID_ABILITY_SCORE"));
    }

    @Test
    void shouldRefuseAsInvalidRequest_whenSpeciesIsUnknown() throws Exception {
        createHero(api().newLoggedPlayer(), createHeroBody(uniqueHeroName(), "TROLL", "WARRIOR", 10, 10, 10, 10, 10, 10))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void shouldRefuseAsInvalidRequest_whenHeroClassIsUnknown() throws Exception {
        createHero(api().newLoggedPlayer(), createHeroBody(uniqueHeroName(), "HUMAN", "BARD", 10, 10, 10, 10, 10, 10))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void shouldRefuseAsInvalidRequest_whenAnAbilityIsMissing() throws Exception {
        String body = """
                {"name":"%s","species":"HUMAN","heroClass":"WARRIOR","abilities":{"strength":10}}"""
                .formatted(uniqueHeroName());

        createHero(api().newLoggedPlayer(), body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void shouldRefuseAsInvalidRequest_whenAFieldIsMissing() throws Exception {
        createHero(api().newLoggedPlayer(), "{\"species\":\"HUMAN\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void shouldListThePlayersHeroesOldestFirst_whenPlayerHasHeroes() throws Exception {
        var player = api().newLoggedPlayer();
        String first = uniqueHeroName();
        String second = uniqueHeroName();
        createHero(player, createHeroBody(first, "DWARF", "WARRIOR", 10, 10, 10, 10, 10, 10)).andExpect(status().isCreated());
        Thread.sleep(5);
        createHero(player, createHeroBody(second, "HUMAN", "RANGER", 10, 10, 10, 10, 10, 10)).andExpect(status().isCreated());

        mvc.perform(get("/heroes").header("Authorization", player.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").isNotEmpty())
                .andExpect(jsonPath("$[0].name").value(first))
                .andExpect(jsonPath("$[0].species").value("DWARF"))
                .andExpect(jsonPath("$[0].heroClass").value("WARRIOR"))
                .andExpect(jsonPath("$[0].level").value(1))
                .andExpect(jsonPath("$[1].name").value(second))
                .andExpect(jsonPath("$[1].heroClass").value("RANGER"));
    }

    @Test
    void shouldReturnAnEmptyList_whenPlayerHasNoHero() throws Exception {
        mvc.perform(get("/heroes").header("Authorization", api().newLoggedPlayer().bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
