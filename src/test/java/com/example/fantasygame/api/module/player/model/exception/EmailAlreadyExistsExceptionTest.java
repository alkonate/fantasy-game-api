package com.example.fantasygame.api.module.player.model.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailAlreadyExistsExceptionTest {

    @Test
    void shouldBeAPlayerValidationException_whenCreated() {
        assertInstanceOf(PlayerValidationException.class, new EmailAlreadyExistsException("aria@example.com"));
    }

    @Test
    void shouldMentionEmail_inMessage() {
        assertTrue(new EmailAlreadyExistsException("aria@example.com").getMessage().contains("aria@example.com"));
    }

    @Test
    void shouldBeEqual_whenEmailsAreEqual() {
        assertEquals(new EmailAlreadyExistsException("aria@example.com"), new EmailAlreadyExistsException("aria@example.com"));
    }

    @Test
    void shouldNotBeEqual_whenEmailsDiffer() {
        assertNotEquals(new EmailAlreadyExistsException("aria@example.com"), new EmailAlreadyExistsException("arya@example.com"));
    }

    @Test
    void shouldThrowNullPointerException_whenEmailIsNull() {
        assertThrows(NullPointerException.class, () -> new EmailAlreadyExistsException(null));
    }
}
