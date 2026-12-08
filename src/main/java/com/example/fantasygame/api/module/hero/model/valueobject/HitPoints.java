package com.example.fantasygame.api.module.hero.model.valueobject;

import com.example.fantasygame.api.module.hero.model.Exception.InvalidHitPointsException;

public record HitPoints(int value) {

    public HitPoints {
        if (value < 1) {
            throw new InvalidHitPointsException("Max hit xp cannot be below 1.");
        }
    }

    public static HitPoints of(int value){
        return new HitPoints(value);
    }

    /** Class base HP + Constitution modifier, never below 1. */
    public static HitPoints atLevelOne(int classBaseHp, int constitutionModifier) {
        return new HitPoints(Math.max(1, classBaseHp + constitutionModifier));
    }

    /** Gain per level: class base HP / 2 + Constitution modifier, never below 1. */
    public HitPoints afterLevelUp(int classBaseHp, int constitutionModifier) {
        return new HitPoints(value + Math.max(1, classBaseHp / 2 + constitutionModifier));
    }
}
