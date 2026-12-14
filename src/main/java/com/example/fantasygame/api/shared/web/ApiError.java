package com.example.fantasygame.api.shared.web;

/**
 * Body of every error response.
 *
 * @param error       stable code for clients (e.g. {@code LOBBY_FULL})
 * @param description human readable explanation
 */
public record ApiError(String error, String description) {
}
