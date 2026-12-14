package com.example.fantasygame.api.module.player.infrastructure.web;

import java.util.UUID;

/** @param token bearer token to send in {@code Authorization: Bearer <token>} */
public record SessionResponse(String token, UUID playerId) {
}
