package com.example.fantasygame.api.module.player.model.valueobject;

import com.example.fantasygame.api.module.player.model.exception.InvalidEmailException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {

    // --- Valid addresses ---

    @ParameterizedTest
    @ValueSource(strings = {"aria@example.com", "a.b+c@sub.example.org", "x@y.z"})
    void shouldKeepValue_whenEmailIsValid(String value) {
        assertEquals(value, Email.of(value).value());
    }

    // --- Format ---

    @Test
    void shouldThrowNullPointerException_whenValueIsNull() {
        assertThrows(NullPointerException.class, () -> Email.of(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "aria",
            "aria@",
            "@example.com",
            "aria@example",
            "aria@example.",
            "aria@.com",
            "aria@@example.com",
            "aria@x@example.com",
            "ar ia@example.com",
            "aria@exa mple.com",
            " aria@example.com"
    })
    void shouldThrowInvalidEmailException_whenFormatIsInvalid(String value) {
        assertThrows(InvalidEmailException.class, () -> Email.of(value));
    }

    // --- Case-insensitive identity ---

    @Test
    void shouldBeEqual_whenOnlyCaseDiffers() {
        assertEquals(Email.of("aria@example.com"), Email.of("Aria@Example.COM"));
    }

    @Test
    void shouldHaveSameHashCode_whenOnlyCaseDiffers() {
        assertEquals(Email.of("aria@example.com").hashCode(), Email.of("ARIA@EXAMPLE.COM").hashCode());
    }

    @Test
    void shouldNotBeEqual_whenValuesDiffer() {
        assertNotEquals(Email.of("aria@example.com"), Email.of("arya@example.com"));
    }

    @Test
    void shouldKeepOriginalCase_whenPrinted() {
        assertEquals("Aria@Example.com", Email.of("Aria@Example.com").toString());
    }
}
