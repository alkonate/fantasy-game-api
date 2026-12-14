package com.example.fantasygame.api.module.player.infrastructure.web;

import com.example.fantasygame.api.shared.web.ApiTestClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static com.example.fantasygame.api.shared.web.ApiTestClient.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SessionControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void shouldOpenASession_whenCredentialsAreValid() throws Exception {
        var player = new ApiTestClient(mvc).newLoggedPlayer();

        mvc.perform(post("/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(player.email().toUpperCase(), PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.playerId").value(player.id().toString()));
    }

    @Test
    void shouldRefuseAsInvalidCredentials_whenPasswordIsWrong() throws Exception {
        var player = new ApiTestClient(mvc).newLoggedPlayer();

        mvc.perform(post("/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(player.email(), "wrong-password")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("INVALID_CREDENTIALS"));
    }

    @Test
    void shouldRefuseAsInvalidCredentials_whenEmailIsUnknown() throws Exception {
        mvc.perform(post("/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(uniqueUsername() + "@test.com", PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("INVALID_CREDENTIALS"));
    }
}
