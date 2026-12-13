package com.example.fantasygame.api.module.player.infrastructure;

import com.example.fantasygame.api.module.player.model.PasswordHasher;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;

public class FakePasswordHasher implements PasswordHasher {
    @Override
    public HashedPassword hash(PlainPassword plainPassword) {
        return new HashedPassword("hashed_" + plainPassword.plain());
    }

    @Override
    public boolean verify(PlainPassword plainPassword, HashedPassword hashedPassword) {
        return hash(plainPassword).equals(hashedPassword);
    }
}
