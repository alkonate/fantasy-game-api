package com.example.fantasygame.api.module.player.model;

import com.example.fantasygame.api.module.player.model.exception.InvalidCredentialsException;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private static final Username USERNAME = Username.of("Aria");
    private static final Email EMAIL = Email.of("aria@example.com");
    private static final HashedPassword PASSWORD = HashedPassword.of("hashed_secret123!");

    @Nested
    class Registration {

        @Test
        void shouldGenerateId_whenPlayerIsRegistered() {
            assertNotNull(Player.register(USERNAME, EMAIL, PASSWORD).id());
        }

        @Test
        void shouldKeepAttributes_whenPlayerIsRegistered() {
            Player player = Player.register(USERNAME, EMAIL, PASSWORD);

            assertEquals(USERNAME, player.username());
            assertEquals(EMAIL, player.email());
            assertEquals(PASSWORD, player.password());
        }

        @Test
        void shouldGenerateDistinctIds_whenRegisteredTwice() {
            Player first = Player.register(USERNAME, EMAIL, PASSWORD);
            Player second = Player.register(USERNAME, EMAIL, PASSWORD);

            assertNotEquals(first.id(), second.id());
        }

        @Test
        void shouldThrowNullPointerException_whenUsernameIsNull() {
            assertThrows(NullPointerException.class, () -> Player.register(null, EMAIL, PASSWORD));
        }

        @Test
        void shouldThrowNullPointerException_whenEmailIsNull() {
            assertThrows(NullPointerException.class, () -> Player.register(USERNAME, null, PASSWORD));
        }

        @Test
        void shouldThrowNullPointerException_whenPasswordIsNull() {
            assertThrows(NullPointerException.class, () -> Player.register(USERNAME, EMAIL, null));
        }
    }

    @Nested
    class Restoration {

        @Test
        void shouldKeepGivenId_whenPlayerIsRestored() {
            PlayerId id = PlayerId.generate();

            assertEquals(id, Player.restore(id, USERNAME, EMAIL, PASSWORD).id());
        }

        @Test
        void shouldThrowNullPointerException_whenRestoredIdIsNull() {
            assertThrows(NullPointerException.class, () -> Player.restore(null, USERNAME, EMAIL, PASSWORD));
        }
    }

    @Nested
    class IdentityAndEquality {

        @Test
        void shouldBeEqual_whenIdsAreEqualAndAttributesDiffer() {
            PlayerId id = PlayerId.generate();
            Player player = Player.restore(id, USERNAME, EMAIL, PASSWORD);
            Player renamed = Player.restore(id, Username.of("Arya"), Email.of("arya@example.com"), HashedPassword.of("other"));

            assertEquals(player, renamed);
        }

        @Test
        void shouldHaveSameHashCode_whenIdsAreEqual() {
            PlayerId id = PlayerId.generate();
            Player player = Player.restore(id, USERNAME, EMAIL, PASSWORD);
            Player renamed = Player.restore(id, Username.of("Arya"), Email.of("arya@example.com"), HashedPassword.of("other"));

            assertEquals(player.hashCode(), renamed.hashCode());
        }

        @Test
        void shouldNotBeEqual_whenIdsDifferAndAttributesAreEqual() {
            Player first = Player.register(USERNAME, EMAIL, PASSWORD);
            Player second = Player.register(USERNAME, EMAIL, PASSWORD);

            assertNotEquals(first, second);
        }

        @Test
        void shouldNotBeEqual_whenComparedWithNull() {
            assertNotEquals(null, Player.register(USERNAME, EMAIL, PASSWORD));
        }

        @Test
        void shouldNotBeEqual_whenComparedWithAnotherType() {
            Player player = Player.register(USERNAME, EMAIL, PASSWORD);

            assertNotEquals(player.id(), player);
        }
    }

    @Nested
    class Authentication {

        /** Deterministic hasher: the hash of "x" is "hashed_x". */
        private final PasswordHasher hasher = new PasswordHasher() {
            @Override
            public HashedPassword hash(PlainPassword plainPassword) {
                return HashedPassword.of("hashed_" + plainPassword.plain());
            }

            @Override
            public boolean verify(PlainPassword plainPassword, HashedPassword hashedPassword) {
                return hash(plainPassword).equals(hashedPassword);
            }
        };

        private final Player player = Player.register(USERNAME, EMAIL, PASSWORD);

        @Test
        void shouldAuthenticate_whenPasswordMatches() {
            assertDoesNotThrow(() -> player.authenticate(PlainPassword.of("secret123!"), hasher));
        }

        @Test
        void shouldThrowInvalidCredentialsException_whenPasswordDoesNotMatch() {
            assertThrows(InvalidCredentialsException.class,
                    () -> player.authenticate(PlainPassword.of("wrongPass99!"), hasher));
        }

        @Test
        void shouldThrowInvalidCredentialsException_whenPasswordDiffersOnlyByCase() {
            assertThrows(InvalidCredentialsException.class,
                    () -> player.authenticate(PlainPassword.of("SECRET123!"), hasher));
        }

        @Test
        void shouldThrowNullPointerException_whenPasswordIsNull() {
            assertThrows(NullPointerException.class, () -> player.authenticate(null, hasher));
        }

        @Test
        void shouldThrowNullPointerException_whenHasherIsNull() {
            assertThrows(NullPointerException.class,
                    () -> player.authenticate(PlainPassword.of("secret123!"), null));
        }
    }
}
