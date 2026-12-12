package com.example.fantasygame.api.module.player.model.Exception;

import com.example.fantasygame.api.module.hero.model.Exception.PlayerValidationException;

import java.util.Objects;

public class EmailAlreadyExistsException extends PlayerValidationException {
    private final String email;

    public EmailAlreadyExistsException(String email) {
        super("Player " + email + " already exists");
        this.email = Objects.requireNonNull(email, "email is required");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmailAlreadyExistsException that)) return false;
        return Objects.equals(email, that.email)
                && Objects.equals(getMessage(), that.getMessage());
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, getMessage());
    }
}