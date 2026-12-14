package com.example.fantasygame.api.module.player.infrastructure.web;

import com.example.fantasygame.api.shared.web.ApiTestClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static com.example.fantasygame.api.shared.web.ApiTestClient.*;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PlayerControllerTest {

    @Autowired
    private MockMvc mvc;

    private ApiTestClient api() {
        return new ApiTestClient(mvc);
    }

    @Test
    void shouldCreateTheAccount_whenRequestIsValid() throws Exception {
        String username = uniqueUsername();

        mvc.perform(post("/players").contentType(MediaType.APPLICATION_JSON)
                        .content(createPlayerBody(username, username + "@test.com", PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/players/[0-9a-f-]{36}")))
                .andExpect(jsonPath("$.playerId").isNotEmpty());
    }

    @Test
    void shouldRefuseWithConflict_whenUsernameIsAlreadyUsed() throws Exception {
        var existing = api().newLoggedPlayer();

        mvc.perform(post("/players").contentType(MediaType.APPLICATION_JSON)
                        .content(createPlayerBody(existing.username(), uniqueUsername() + "@test.com", PASSWORD)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("USERNAME_ALREADY_USED"));
    }

    @Test
    void shouldRefuseWithConflict_whenEmailIsAlreadyUsed() throws Exception {
        var existing = api().newLoggedPlayer();

        mvc.perform(post("/players").contentType(MediaType.APPLICATION_JSON)
                        .content(createPlayerBody(uniqueUsername(), existing.email(), PASSWORD)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("EMAIL_ALREADY_USED"));
    }

    @Test
    void shouldRefuseAsBadRequest_whenUsernameIsInvalid() throws Exception {
        mvc.perform(post("/players").contentType(MediaType.APPLICATION_JSON)
                        .content(createPlayerBody("a!", uniqueUsername() + "@test.com", PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_USERNAME"));
    }

    @Test
    void shouldRefuseAsBadRequest_whenPasswordIsTooShort() throws Exception {
        String username = uniqueUsername();

        mvc.perform(post("/players").contentType(MediaType.APPLICATION_JSON)
                        .content(createPlayerBody(username, username + "@test.com", "short")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_PASSWORD"));
    }

    @Test
    void shouldRefuseAsInvalidRequest_whenAFieldIsMissing() throws Exception {
        mvc.perform(post("/players").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + uniqueUsername() + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void shouldReturnTheProfileWithoutPassword_whenPlayerViewsTheirOwnProfile() throws Exception {
        var player = api().newLoggedPlayer();

        mvc.perform(get("/players/" + player.id()).header("Authorization", player.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.playerId").value(player.id().toString()))
                .andExpect(jsonPath("$.username").value(player.username()))
                .andExpect(jsonPath("$.email").value(player.email()))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldRefuseWithForbidden_whenPlayerViewsAnotherPlayersProfile() throws Exception {
        var player = api().newLoggedPlayer();
        var other = api().newLoggedPlayer();

        mvc.perform(get("/players/" + other.id()).header("Authorization", player.bearer()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("PROFILE_ACCESS_DENIED"));
    }
}
