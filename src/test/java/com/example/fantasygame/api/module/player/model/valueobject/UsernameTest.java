package com.example.fantasygame.api.module.player.model.valueobject;

import com.example.fantasygame.api.module.player.model.exception.InvalidUsernameException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class UsernameTest {

    // --- Valid usernames ---

    @ParameterizedTest
    @ValueSource(strings = {"Aria", "aria_42", "A_1", "__Thorin__", "007"})
    void shouldKeepValue_whenUsernameIsValid(String value) {
        assertEquals(value, Username.of(value).value());
    }

    @Test
    void shouldAccept_whenUsernameHasMinimumLength() {
        assertDoesNotThrow(() -> Username.of("abc"));
    }

    @Test
    void shouldAccept_whenUsernameHasMaximumLength() {
        assertDoesNotThrow(() -> Username.of("a".repeat(30)));
    }

    // --- Length ---

    @Test
    void shouldThrowNullPointerException_whenValueIsNull() {
        assertThrows(NullPointerException.class, () -> Username.of(null));
    }

    @Test
    void shouldThrowInvalidUsernameException_whenUsernameIsEmpty() {
        assertThrows(InvalidUsernameException.class, () -> Username.of(""));
    }

    @Test
    void shouldThrowInvalidUsernameException_whenUsernameIsShorterThanMinimum() {
        assertThrows(InvalidUsernameException.class, () -> Username.of("ab"));
    }

    @Test
    void shouldThrowInvalidUsernameException_whenUsernameIsLongerThanMaximum() {
        assertThrows(InvalidUsernameException.class, () -> Username.of("a".repeat(31)));
    }

    // --- Allowed characters: ASCII letters, digits, underscore ---

    @ParameterizedTest
    @ValueSource(strings = {"Éowyn", "ari a", " aria", "aria ", "ari-a", "aria!", "aria@x", "ari.a", "ari\ta"})
    void shouldThrowInvalidUsernameException_whenUsernameContainsForbiddenCharacter(String value) {
        assertThrows(InvalidUsernameException.class, () -> Username.of(value));
    }

    // --- Case-insensitive identity ---

    @Test
    void shouldBeEqual_whenOnlyCaseDiffers() {
        assertEquals(Username.of("aria"), Username.of("aRia"));
    }

    @Test
    void shouldHaveSameHashCode_whenOnlyCaseDiffers() {
        assertEquals(Username.of("aria").hashCode(), Username.of("ARIA").hashCode());
    }

    @Test
    void shouldNotBeEqual_whenValuesDiffer() {
        assertNotEquals(Username.of("aria"), Username.of("arya"));
    }

    @Test
    void shouldKeepOriginalCase_whenPrinted() {
        assertEquals("aRia", Username.of("aRia").toString());
    }
}
