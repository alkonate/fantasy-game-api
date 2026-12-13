package com.example.fantasygame.api.module.player.application;

public record CreatePlayerAccountCommand(String username, String email, String plainPassword) {}
