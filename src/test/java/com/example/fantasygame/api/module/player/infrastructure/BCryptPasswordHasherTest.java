package com.example.fantasygame.api.module.player.infrastructure;

import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BCryptPasswordHasherTest {

    private final BCryptPasswordHasher hasher = new BCryptPasswordHasher();
    private final PlainPassword password = PlainPassword.of("secret123");

    @Test
    void shouldNotStoreThePlainPassword_whenHashing() {
        HashedPassword hashed = hasher.hash(password);

        assertNotEquals(password.plain(), hashed.hashed());
    }

    @Test
    void shouldVerify_whenPasswordIsTheHashedOne() {
        assertTrue(hasher.verify(password, hasher.hash(password)));
    }

    @Test
    void shouldNotVerify_whenPasswordIsAnotherOne() {
        assertFalse(hasher.verify(PlainPassword.of("other1234"), hasher.hash(password)));
    }
}
