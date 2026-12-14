package com.example.fantasygame.api.module.player.infrastructure.web;

import java.util.Objects;

/** Body of {@code POST /sessions}. A missing field makes the request malformed (400). */
public record CreateSessionRequest(String email, String password) {
    public CreateSessionRequest {
        Objects.requireNonNull(email, "email is required");
        Objects.requireNonNull(password, "password is required");
    }
}
