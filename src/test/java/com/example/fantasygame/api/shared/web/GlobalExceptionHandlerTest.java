package com.example.fantasygame.api.shared.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void shouldRefuseAsInvalidRequest_whenBodyIsNotJson() throws Exception {
        mvc.perform(post("/players").contentType(MediaType.APPLICATION_JSON).content("not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void shouldRefuseAsInvalidRequest_whenPathIdIsNotAUuid() throws Exception {
        var player = new ApiTestClient(mvc).newLoggedPlayer();

        mvc.perform(get("/lobbies/not-a-uuid").header("Authorization", player.bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void shouldAnswerNotFoundWithTheCommonShape_whenRouteDoesNotExist() throws Exception {
        var player = new ApiTestClient(mvc).newLoggedPlayer();

        mvc.perform(get("/unknown").header("Authorization", player.bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }
}
