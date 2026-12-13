package com.example.fantasygame.api.module.player.model.valueobject;

import com.example.fantasygame.api.module.player.model.exception.InvalidUsernameException;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public record Username(String value) {

    public static final int MIN_LENGTH = 3;
    public static final int MAX_LENGTH = 30;

    // ASCII letters, digits and underscore only.
    private static final Pattern FORMAT = Pattern.compile("^[A-Za-z0-9_]+$");

    public Username {
        Objects.requireNonNull(value, "username must not be null");
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new InvalidUsernameException(
                    "Username must contain between " + MIN_LENGTH + " and " + MAX_LENGTH + " characters.");
        }
        if (!FORMAT.matcher(value).matches()) {
            throw new InvalidUsernameException(
                    "Username must contain only ASCII letters, digits and underscores.");
        }
    }

    public static Username of(String username) {
        return new Username(username);
    }

    @Override
    public String toString() {
        return value;
    }

    // Usernames are case-insensitive: "aria" and "aRia" are the same username.
    @Override
    public boolean equals(Object o) {
        return o instanceof Username(String other)
                && value.toLowerCase(Locale.ROOT).equals(other.toLowerCase(Locale.ROOT));
    }

    @Override
    public int hashCode() {
        return value.toLowerCase(Locale.ROOT).hashCode();
    }
}
