package com.example.fantasygame.api.shared.web;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Opaque bearer tokens issued at login, kept in memory (lost on restart). The session belongs to the web layer,
 * not to the domain: login only proves the credentials and returns the player id.
 */
public class SessionRegistry {
    private static final int TOKEN_BYTES = 32;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, UUID> playerByToken = new ConcurrentHashMap<>();

    public String open(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId must not be null");
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        playerByToken.put(token, playerId);
        return token;
    }

    public Optional<UUID> playerOf(String token) {
        return token == null ? Optional.empty() : Optional.ofNullable(playerByToken.get(token));
    }
}
