package com.example.fantasygame.api.module.player.model.valueobject;

import com.example.fantasygame.api.module.player.model.exception.InvalidPasswordException;

import java.util.Objects;

public record PlainPassword(String plain) {

    public static final int MIN_LENGTH = 8;

    public PlainPassword {
        Objects.requireNonNull(plain, "password must not be null");
        if (plain.length() < MIN_LENGTH) {
            throw new InvalidPasswordException(
                    "Password must contain at least " + MIN_LENGTH + " characters.");
        }
    }

    public static PlainPassword of(String plainPassword) {
        return new PlainPassword(plainPassword);
    }

    // Never expose the secret (logs, exception messages).
    @Override
    public String toString() {
        return "PlainPassword[****]";
    }
}
