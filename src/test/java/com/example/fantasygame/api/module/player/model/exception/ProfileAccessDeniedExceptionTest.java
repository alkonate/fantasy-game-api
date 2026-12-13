package com.example.fantasygame.api.module.player.model.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProfileAccessDeniedExceptionTest {

    @Test
    void shouldHaveGenericMessage_whenCreated() {
        assertEquals("A player can only view their own profile.", new ProfileAccessDeniedException().getMessage());
    }
}
