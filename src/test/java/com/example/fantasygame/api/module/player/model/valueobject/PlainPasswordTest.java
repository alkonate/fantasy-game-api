package com.example.fantasygame.api.module.player.model.valueobject;

import com.example.fantasygame.api.module.player.model.exception.InvalidPasswordException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlainPasswordTest {

    @Test
    void shouldKeepValue_whenPasswordIsValid() {
        assertEquals("secret123!", PlainPassword.of("secret123!").plain());
    }

    @Test
    void shouldAccept_whenPasswordHasMinimumLength() {
        assertDoesNotThrow(() -> PlainPassword.of("a".repeat(8)));
    }

    @Test
    void shouldThrowInvalidPasswordException_whenPasswordIsShorterThanMinimum() {
        assertThrows(InvalidPasswordException.class, () -> PlainPassword.of("a".repeat(7)));
    }

    @Test
    void shouldThrowInvalidPasswordException_whenPasswordIsEmpty() {
        assertThrows(InvalidPasswordException.class, () -> PlainPassword.of(""));
    }

    @Test
    void shouldThrowNullPointerException_whenValueIsNull() {
        assertThrows(NullPointerException.class, () -> PlainPassword.of(null));
    }

    @Test
    void shouldNotExposeSecret_whenPrinted() {
        assertFalse(PlainPassword.of("secret123!").toString().contains("secret123!"));
    }
}
