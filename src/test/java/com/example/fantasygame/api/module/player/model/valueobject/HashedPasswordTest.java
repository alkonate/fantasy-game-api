package com.example.fantasygame.api.module.player.model.valueobject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HashedPasswordTest {

    @Test
    void shouldKeepValue_whenCreated() {
        assertEquals("hashed_secret123!", HashedPassword.of("hashed_secret123!").hashed());
    }

    @Test
    void shouldBeEqual_whenHashesAreEqual() {
        assertEquals(HashedPassword.of("hashed_secret123!"), HashedPassword.of("hashed_secret123!"));
    }

    @Test
    void shouldThrowNullPointerException_whenValueIsNull() {
        assertThrows(NullPointerException.class, () -> HashedPassword.of(null));
    }

    @Test
    void shouldNotExposeHash_whenPrinted() {
        assertFalse(HashedPassword.of("hashed_secret123!").toString().contains("hashed_secret123!"));
    }
}
