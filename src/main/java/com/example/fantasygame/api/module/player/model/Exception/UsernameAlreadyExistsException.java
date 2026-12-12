package com.example.fantasygame.api.module.player.model.Exception;

import com.example.fantasygame.api.module.hero.model.Exception.PlayerValidationException;

import java.util.Objects;

public class UsernameAlreadyExistsException extends PlayerValidationException {
   private final String username;

    public UsernameAlreadyExistsException(String username) {
            super("Player " + username + " already exists");
            this.username = Objects.requireNonNull(username, "username is required");
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof UsernameAlreadyExistsException that)) return false;
            return Objects.equals(username, that.username)
                    && Objects.equals(getMessage(), that.getMessage());
        }

        @Override
        public int hashCode() {
            return Objects.hash(username, getMessage());
        }
    }