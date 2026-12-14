package com.example.fantasygame.api.shared.web;

import java.util.Objects;
import java.util.UUID;

/** Identity of the player resolved from the bearer token; injected into controller methods. */
public record AuthenticatedPlayer(UUID id) {
    public AuthenticatedPlayer {
        Objects.requireNonNull(id, "id must not be null");
    }
}
