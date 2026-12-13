package com.example.fantasygame.api.module.hero.model.exception;

/**
 * A player tried to list another player's hero profiles. The message does not tell whether that player exists.
 */
public class HeroListAccessDeniedException extends RuntimeException {

    public static final String MESSAGE = "A player can only list their own hero profiles.";

    public HeroListAccessDeniedException() {
        super(MESSAGE);
    }
}
