package com.example.fantasygame.api.module.lobby.infrastructure.web;

import com.example.fantasygame.api.shared.web.ApiTestClient;
import com.example.fantasygame.api.shared.web.ApiTestClient.LoggedPlayer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LobbyControllerTest {

    @Autowired
    private MockMvc mvc;

    private ApiTestClient api() {
        return new ApiTestClient(mvc);
    }

    private UUID heroOf(LoggedPlayer owner) throws Exception {
        return api().createHero(owner);
    }

    private static String chooseHeroBody(UUID heroId) {
        return "{\"heroId\":\"" + heroId + "\"}";
    }

    @Test
    void shouldOpenALobbyHostedByThePlayer_whenAuthenticated() throws Exception {
        var host = api().newLoggedPlayer();

        mvc.perform(post("/lobbies").header("Authorization", host.bearer()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/lobbies/[0-9a-f-]{36}")))
                .andExpect(jsonPath("$.lobbyId").isNotEmpty());
    }

    @Test
    void shouldRefuseWithConflict_whenPlayerOpensASecondLobby() throws Exception {
        var host = api().newLoggedPlayer();
        api().openLobby(host);

        mvc.perform(post("/lobbies").header("Authorization", host.bearer()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("PLAYER_ALREADY_IN_LOBBY_OR_GAME"));
    }

    @Test
    void shouldListTheOpenLobby_whenItCanBeJoined() throws Exception {
        var host = api().newLoggedPlayer();
        UUID lobbyId = api().openLobby(host);

        mvc.perform(get("/lobbies").header("Authorization", api().newLoggedPlayer().bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].lobbyId", hasItem(lobbyId.toString())));
    }

    @Test
    void shouldReturnTheDetails_whenRequesterIsAMember() throws Exception {
        var host = api().newLoggedPlayer();
        UUID lobbyId = api().openLobby(host);

        mvc.perform(get("/lobbies/" + lobbyId).header("Authorization", host.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lobbyId").value(lobbyId.toString()))
                .andExpect(jsonPath("$.hostId").value(host.id().toString()))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.members[0].playerId").value(host.id().toString()));
    }

    @Test
    void shouldRefuseWithForbidden_whenRequesterIsNotAMember() throws Exception {
        UUID lobbyId = api().openLobby(api().newLoggedPlayer());

        mvc.perform(get("/lobbies/" + lobbyId).header("Authorization", api().newLoggedPlayer().bearer()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("PLAYER_NOT_IN_LOBBY"));
    }

    @Test
    void shouldRefuseWithNotFound_whenLobbyDoesNotExist() throws Exception {
        mvc.perform(get("/lobbies/" + UUID.randomUUID()).header("Authorization", api().newLoggedPlayer().bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("LOBBY_NOT_FOUND"));
    }

    @Test
    void shouldJoinTheLobby_whenItIsOpen() throws Exception {
        UUID lobbyId = api().openLobby(api().newLoggedPlayer());
        var player = api().newLoggedPlayer();

        mvc.perform(post("/lobbies/" + lobbyId + "/players").header("Authorization", player.bearer()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/lobbies/" + lobbyId + "/players/" + player.id()));
    }

    @Test
    void shouldRefuseWithConflict_whenPlayerJoinsALobbyTwice() throws Exception {
        var host = api().newLoggedPlayer();
        UUID lobbyId = api().openLobby(host);

        mvc.perform(post("/lobbies/" + lobbyId + "/players").header("Authorization", host.bearer()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("PLAYER_ALREADY_IN_LOBBY_OR_GAME"));
    }

    @Test
    void shouldSelectTheHero_whenHeroBelongsToThePlayer() throws Exception {
        var host = api().newLoggedPlayer();
        UUID lobbyId = api().openLobby(host);
        UUID heroId = heroOf(host);

        mvc.perform(put("/lobbies/" + lobbyId + "/players/" + host.id() + "/hero")
                        .header("Authorization", host.bearer())
                        .contentType(MediaType.APPLICATION_JSON).content(chooseHeroBody(heroId)))
                .andExpect(status().isNoContent());

        mvc.perform(get("/lobbies/" + lobbyId).header("Authorization", host.bearer()))
                .andExpect(jsonPath("$.members[0].heroId").value(heroId.toString()));
    }

    @Test
    void shouldRefuseWithNotFound_whenHeroBelongsToAnotherPlayer() throws Exception {
        var host = api().newLoggedPlayer();
        UUID lobbyId = api().openLobby(host);
        UUID othersHero = heroOf(api().newLoggedPlayer());

        mvc.perform(put("/lobbies/" + lobbyId + "/players/" + host.id() + "/hero")
                        .header("Authorization", host.bearer())
                        .contentType(MediaType.APPLICATION_JSON).content(chooseHeroBody(othersHero)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("HERO_NOT_FOUND"));
    }

    @Test
    void shouldRefuseWithForbidden_whenPlayerSelectsAHeroForAnotherPlayer() throws Exception {
        var host = api().newLoggedPlayer();
        UUID lobbyId = api().openLobby(host);
        var other = api().newLoggedPlayer();

        mvc.perform(put("/lobbies/" + lobbyId + "/players/" + other.id() + "/hero")
                        .header("Authorization", host.bearer())
                        .contentType(MediaType.APPLICATION_JSON).content(chooseHeroBody(heroOf(other))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN_ACTION"));
    }

    private UUID lobbyWithHeroChosenBy(LoggedPlayer host) throws Exception {
        UUID lobbyId = api().openLobby(host);
        mvc.perform(put("/lobbies/" + lobbyId + "/players/" + host.id() + "/hero")
                        .header("Authorization", host.bearer())
                        .contentType(MediaType.APPLICATION_JSON).content(chooseHeroBody(heroOf(host))))
                .andExpect(status().isNoContent());
        return lobbyId;
    }

    @Test
    void shouldLockTheLobby_whenHostLocksItAndEveryMemberChoseAHero() throws Exception {
        var host = api().newLoggedPlayer();
        UUID lobbyId = lobbyWithHeroChosenBy(host);

        mvc.perform(post("/lobbies/" + lobbyId + "/lock").header("Authorization", host.bearer()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/lobbies/" + lobbyId).header("Authorization", host.bearer()))
                .andExpect(jsonPath("$.status").value("LOCKED"));
    }

    @Test
    void shouldRefuseWithForbidden_whenAMemberWhoIsNotTheHostLocks() throws Exception {
        var host = api().newLoggedPlayer();
        UUID lobbyId = lobbyWithHeroChosenBy(host);
        var member = api().newLoggedPlayer();
        mvc.perform(post("/lobbies/" + lobbyId + "/players").header("Authorization", member.bearer()))
                .andExpect(status().isCreated());

        mvc.perform(post("/lobbies/" + lobbyId + "/lock").header("Authorization", member.bearer()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("NOT_LOBBY_HOST"));
    }

    @Test
    void shouldRefuseWithConflict_whenLobbyIsAlreadyLocked() throws Exception {
        var host = api().newLoggedPlayer();
        UUID lobbyId = lobbyWithHeroChosenBy(host);
        mvc.perform(post("/lobbies/" + lobbyId + "/lock").header("Authorization", host.bearer()))
                .andExpect(status().isNoContent());

        mvc.perform(post("/lobbies/" + lobbyId + "/lock").header("Authorization", host.bearer()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("LOBBY_NOT_OPEN"));
    }

    @Test
    void shouldRefuseWithNotFound_whenLockingALobbyThatDoesNotExist() throws Exception {
        mvc.perform(post("/lobbies/" + UUID.randomUUID() + "/lock")
                        .header("Authorization", api().newLoggedPlayer().bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("LOBBY_NOT_FOUND"));
    }
}
