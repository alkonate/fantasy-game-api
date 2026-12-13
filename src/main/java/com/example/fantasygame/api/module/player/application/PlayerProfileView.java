package com.example.fantasygame.api.module.player.application;

import com.example.fantasygame.api.module.player.model.Player;

import java.util.Objects;
import java.util.UUID;

/**
 * Read model of a player's profile. Deliberately has no password field: the password is never returned.
 */
public record PlayerProfileView(UUID playerId, String username, String email) {

    public static PlayerProfileView of(Player player) {
        Objects.requireNonNull(player, "player must not be null");
        return new PlayerProfileView(player.id().value(), player.username().value(), player.email().value());
    }
}
