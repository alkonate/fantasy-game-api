package com.example.fantasygame.api.shared.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void shouldRefuseAsNotAuthenticated_whenTokenIsMissing() throws Exception {
        mvc.perform(get("/lobbies"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("NOT_AUTHENTICATED"))
                .andExpect(jsonPath("$.description").isNotEmpty());
    }

    @Test
    void shouldRefuseAsNotAuthenticated_whenTokenIsUnknown() throws Exception {
        mvc.perform(get("/lobbies").header("Authorization", "Bearer unknown"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("NOT_AUTHENTICATED"));
    }

    @Test
    void shouldRefuseAsNotAuthenticated_whenSchemeIsNotBearer() throws Exception {
        var player = new ApiTestClient(mvc).newLoggedPlayer();

        mvc.perform(get("/lobbies").header("Authorization", "Basic " + player.token()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("NOT_AUTHENTICATED"));
    }

    @Test
    void shouldAccept_whenTokenWasIssuedAtLogin() throws Exception {
        var player = new ApiTestClient(mvc).newLoggedPlayer();

        mvc.perform(get("/lobbies").header("Authorization", player.bearer()))
                .andExpect(status().isOk());
    }
}
