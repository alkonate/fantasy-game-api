package com.example.fantasygame.api.module.player.model.valueobject;

public record PlainPassword(String plain) {
    public static PlainPassword of(String plainPassword) {
        return new PlainPassword(plainPassword);
    }
}
