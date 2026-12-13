package com.example.fantasygame.api.module.player.model.valueobject;

import com.example.fantasygame.api.module.player.model.exception.InvalidEmailException;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public record Email(String value) {

    // Simple format: local@domain.ext, a single @, no whitespace, at least one dot in the domain.
    private static final Pattern FORMAT = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public Email {
        Objects.requireNonNull(value, "email must not be null");
        if (!FORMAT.matcher(value).matches()) {
            throw new InvalidEmailException("Email must be a valid address (local@domain.ext).");
        }
    }

    public static Email of(String email) {
        return new Email(email);
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Email(String other)
                && value.toLowerCase(Locale.ROOT).equals(other.toLowerCase(Locale.ROOT));
    }

    @Override
    public int hashCode() {
        return value.toLowerCase(Locale.ROOT).hashCode();
    }
}
