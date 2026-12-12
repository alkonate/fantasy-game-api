package com.example.fantasygame.api.module.player.model.valueobject;

public record HashedPassword(String hashed) {
    public static HashedPassword of(String hashedPassword) {
        return new HashedPassword(hashedPassword);
    }
}
