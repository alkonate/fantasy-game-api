package com.example.fantasygame.api.module.player.model.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvalidCredentialsExceptionTest {

    @Test
    void shouldHaveGenericMessage_whenCreated() {
        assertEquals("Invalid credentials.", new InvalidCredentialsException().getMessage());
    }

    @Test
    void shouldNotBeAPlayerValidationException_whenCreated() {
        assertFalse(PlayerValidationException.class.isInstance(new InvalidCredentialsException()));
    }
}
