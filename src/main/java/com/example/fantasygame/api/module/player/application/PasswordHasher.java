package com.example.fantasygame.api.module.player.application;

import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;

public interface PasswordHasher {
    HashedPassword hash(PlainPassword plainPassword);
    boolean verify(PlainPassword plainPassword, HashedPassword hashedPassword);
}
