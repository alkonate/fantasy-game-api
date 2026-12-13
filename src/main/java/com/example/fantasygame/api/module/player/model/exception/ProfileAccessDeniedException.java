package com.example.fantasygame.api.module.player.model.exception;

/**
 * A player tried to view another player's profile. The message does not tell whether that player exists.
 */
public class ProfileAccessDeniedException extends RuntimeException {

    public static final String MESSAGE = "A player can only view their own profile.";

    public ProfileAccessDeniedException() {
        super(MESSAGE);
    }
}
