package com.example.fantasygame.api.module.player.infrastructure;

import com.example.fantasygame.api.module.player.model.PasswordHasher;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Objects;

public class BCryptPasswordHasher implements PasswordHasher {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public HashedPassword hash(PlainPassword plainPassword) {
        Objects.requireNonNull(plainPassword, "plainPassword must not be null");
        return HashedPassword.of(encoder.encode(plainPassword.plain()));
    }

    @Override
    public boolean verify(PlainPassword plainPassword, HashedPassword hashedPassword) {
        Objects.requireNonNull(plainPassword, "plainPassword must not be null");
        Objects.requireNonNull(hashedPassword, "hashedPassword must not be null");
        return encoder.matches(plainPassword.plain(), hashedPassword.hashed());
    }
}
