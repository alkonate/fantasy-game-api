package com.example.fantasygame.api.shared.web;

/** The authenticated player asks to act on behalf of another player. */
public class ForbiddenActionException extends RuntimeException {
    public ForbiddenActionException() {
        super("Action forbidden to this player");
    }
}
