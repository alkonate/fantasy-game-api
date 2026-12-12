package com.example.fantasygame.api.module.player.model;

import com.example.fantasygame.api.module.player.application.PasswordHasher;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import com.example.fantasygame.api.module.player.model.valueobject.Username;

import java.util.Objects;

public record Guest(
        Username username,
        Email email,
        PlainPassword plainPassword
) {
    public Guest {
        Objects.requireNonNull(username, "username must not be null");
        Objects.requireNonNull(email, "email must not be null");
        Objects.requireNonNull(plainPassword, "plainPassword must not be null");
    }

    public static Guest of(String username, String email, String plainPassword) {
        return new Guest(
                Username.of(username),
                Email.of(email),
                PlainPassword.of(plainPassword)
        );
    }

    public Player toPlayer(PasswordHasher passwordHasher) {
        Objects.requireNonNull(passwordHasher, "passwordHasher must not be null");
        HashedPassword hashedPassword = passwordHasher.hash(plainPassword);
        return Player.register(username, email, hashedPassword);
    }
}

