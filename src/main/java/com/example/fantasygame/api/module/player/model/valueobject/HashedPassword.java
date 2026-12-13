package com.example.fantasygame.api.module.player.model.valueobject;

import java.util.Objects;

public record HashedPassword(String hashed) {

    public HashedPassword {
        Objects.requireNonNull(hashed, "hashed password must not be null");
    }

    public static HashedPassword of(String hashedPassword) {
        return new HashedPassword(hashedPassword);
    }

    // Never expose the hash (logs, exception messages).
    @Override
    public String toString() {
        return "HashedPassword[****]";
    }
}
