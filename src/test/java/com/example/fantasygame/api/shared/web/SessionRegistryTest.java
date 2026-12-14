package com.example.fantasygame.api.shared.web;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SessionRegistryTest {

    private final SessionRegistry sessions = new SessionRegistry();

    @Test
    void shouldResolveThePlayer_whenTokenWasIssued() {
        UUID playerId = UUID.randomUUID();

        String token = sessions.open(playerId);

        assertEquals(playerId, sessions.playerOf(token).orElseThrow());
    }

    @Test
    void shouldIssueADifferentToken_whenTheSamePlayerLogsInTwice() {
        UUID playerId = UUID.randomUUID();

        assertNotEquals(sessions.open(playerId), sessions.open(playerId));
    }

    @Test
    void shouldResolveNoPlayer_whenTokenIsUnknown() {
        assertTrue(sessions.playerOf("unknown").isEmpty());
    }

    @Test
    void shouldResolveNoPlayer_whenTokenIsNull() {
        assertTrue(sessions.playerOf(null).isEmpty());
    }
}
