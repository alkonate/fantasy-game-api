package com.example.fantasygame.api.module.hero.model.exception;

/** A chosen ability score is outside the allowed range (3 to 18): well formed, but refused by the rule. */
public class InvalidAbilityScoreException extends InvalidAbilityException {
    public InvalidAbilityScoreException(String message) { super(message); }
}
