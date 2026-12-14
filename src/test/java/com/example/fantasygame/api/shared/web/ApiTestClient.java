package com.example.fantasygame.api.shared.web;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prepares state through the API for web tests. The Spring context is shared between tests:
 * every player gets a unique username and email.
 */
public final class ApiTestClient {
    public static final String PASSWORD = "secret123";

    private final MockMvc mvc;

    public ApiTestClient(MockMvc mvc) {
        this.mvc = mvc;
    }

    public record LoggedPlayer(UUID id, String token, String username, String email) {
        public String bearer() {
            return "Bearer " + token;
        }
    }

    public static String uniqueUsername() {
        return "p_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    public static String createPlayerBody(String username, String email, String password) {
        return """
                {"username":"%s","email":"%s","password":"%s"}""".formatted(username, email, password);
    }

    public static String loginBody(String email, String password) {
        return """
                {"email":"%s","password":"%s"}""".formatted(email, password);
    }

    public LoggedPlayer newLoggedPlayer() throws Exception {
        String username = uniqueUsername();
        String email = username + "@test.com";
        String created = mvc.perform(post("/players").contentType(MediaType.APPLICATION_JSON)
                        .content(createPlayerBody(username, email, PASSWORD)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String session = mvc.perform(post("/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, PASSWORD)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return new LoggedPlayer(
                UUID.fromString(JsonPath.read(created, "$.playerId")),
                JsonPath.read(session, "$.token"),
                username,
                email);
    }

    /** Hero names are letters only and unique in the whole system. */
    public static String uniqueHeroName() {
        StringBuilder name = new StringBuilder("Hero");
        for (char c : UUID.randomUUID().toString().replace("-", "").substring(0, 12).toCharArray()) {
            name.append((char) ('a' + Character.digit(c, 16)));
        }
        return name.toString();
    }

    public static String createHeroBody(String name, String species, String heroClass, int strength, int dexterity,
                                        int constitution, int intelligence, int wisdom, int charisma) {
        return """
                {"name":"%s","species":"%s","heroClass":"%s","abilities":{"strength":%d,"dexterity":%d,
                "constitution":%d,"intelligence":%d,"wisdom":%d,"charisma":%d}}""".formatted(
                name, species, heroClass, strength, dexterity, constitution, intelligence, wisdom, charisma);
    }

    public UUID createHero(LoggedPlayer owner) throws Exception {
        String body = mvc.perform(post("/heroes").header("Authorization", owner.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createHeroBody(uniqueHeroName(), "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(JsonPath.read(body, "$.id"));
    }

    public UUID openLobby(LoggedPlayer host) throws Exception {
        String body = mvc.perform(post("/lobbies").header("Authorization", host.bearer()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(JsonPath.read(body, "$.lobbyId"));
    }
}
