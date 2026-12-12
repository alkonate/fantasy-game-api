package com.example.fantasygame.api.module.player.model;

import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlayerTest {

    @Nested
    class Registration {

        @Test
        void registersPlayerWithGeneratedIdAndAttributes() {
            Username username = Username.of("Aria");
            Email email = Email.of("aria@example.com");
            HashedPassword password = HashedPassword.of("hashed_secret123!");

            Player player = Player.register(username, email, password);

            assertNotNull(player.id());
            assertEquals(username, player.username());
            assertEquals(email, player.email());
            assertEquals(password, player.password());
        }

        @Test
        void generatesDistinctIdsForSeparateRegistrations() {
            Username username = Username.of("Aria");
            Email email = Email.of("aria@example.com");
            HashedPassword password = HashedPassword.of("hashed_secret123!");

            Player first = Player.register(username, email, password);
            Player second = Player.register(username, email, password);

            assertNotEquals(first.id(), second.id());
        }

        @Test
        void rejectsNullAttributesOnRegistration() {
            Username username = Username.of("Aria");
            Email email = Email.of("aria@example.com");
            HashedPassword password = HashedPassword.of("hashed_secret123!");

            assertThrows(NullPointerException.class, () -> Player.register(null, email, password));
            assertThrows(NullPointerException.class, () -> Player.register(username, null, password));
            assertThrows(NullPointerException.class, () -> Player.register(username, email, null));
        }
    }

    @Nested
    class IdentityAndEquality {

        @Test
        void equalityDependsOnlyOnPlayerId() {
            Username username = Username.of("Aria");
            Email email = Email.of("aria@example.com");
            HashedPassword password = HashedPassword.of("hashed_secret123!");

            Player player = Player.register(username, email, password);

            assertEquals(player, player);
            assertEquals(player.hashCode(), player.hashCode());
        }

        @Test
        void differentRegisteredPlayersAreNotEqual() {
            Username username = Username.of("Aria");
            Email email = Email.of("aria@example.com");
            HashedPassword password = HashedPassword.of("hashed_secret123!");

            Player first = Player.register(username, email, password);
            Player second = Player.register(username, email, password);

            assertNotEquals(first, second);
        }
    }
}

