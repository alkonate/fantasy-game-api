package com.example.fantasygame.api.module.player.model.exception;

/**
 * Generic login failure: never tells whether the account is unknown or the password is wrong.
 */
public class InvalidCredentialsException extends RuntimeException {

    public static final String MESSAGE = "Invalid credentials.";

    public InvalidCredentialsException() {
        super(MESSAGE);
    }
}
