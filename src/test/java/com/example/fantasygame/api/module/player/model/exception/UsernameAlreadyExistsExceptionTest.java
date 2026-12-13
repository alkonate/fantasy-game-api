package com.example.fantasygame.api.module.player.model.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsernameAlreadyExistsExceptionTest {

    @Test
    void shouldBeAPlayerValidationException_whenCreated() {
        assertInstanceOf(PlayerValidationException.class, new UsernameAlreadyExistsException("Aria"));
    }

    @Test
    void shouldMentionUsername_inMessage() {
        assertTrue(new UsernameAlreadyExistsException("Aria").getMessage().contains("Aria"));
    }

    @Test
    void shouldBeEqual_whenUsernamesAreEqual() {
        assertEquals(new UsernameAlreadyExistsException("Aria"), new UsernameAlreadyExistsException("Aria"));
    }

    @Test
    void shouldNotBeEqual_whenUsernamesDiffer() {
        assertNotEquals(new UsernameAlreadyExistsException("Aria"), new UsernameAlreadyExistsException("Arya"));
    }

    @Test
    void shouldThrowNullPointerException_whenUsernameIsNull() {
        assertThrows(NullPointerException.class, () -> new UsernameAlreadyExistsException(null));
    }
}
