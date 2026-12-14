package com.example.fantasygame.api.module.player.infrastructure.web;

import java.util.Objects;

/** Body of {@code POST /players}. A missing field makes the request malformed (400). */
public record CreatePlayerRequest(String username, String email, String password) {
    public CreatePlayerRequest {
        Objects.requireNonNull(username, "username is required");
        Objects.requireNonNull(email, "email is required");
        Objects.requireNonNull(password, "password is required");
    }
}
