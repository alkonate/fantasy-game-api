package com.example.fantasygame.api.module.player.model;

import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GuestTest {

    private static final Username USERNAME = Username.of("Aria");
    private static final Email EMAIL = Email.of("aria@example.com");
    private static final PlainPassword PASSWORD = PlainPassword.of("secret123!");

    /** Deterministic hasher that remembers the password it received. */
    private static final class RecordingPasswordHasher implements PasswordHasher {
        private PlainPassword received;

        @Override
        public HashedPassword hash(PlainPassword plainPassword) {
            received = plainPassword;
            return HashedPassword.of("hashed_" + plainPassword.plain());
        }

        @Override
        public boolean verify(PlainPassword plainPassword, HashedPassword hashedPassword) {
            return hashedPassword.equals(HashedPassword.of("hashed_" + plainPassword.plain()));
        }
    }

    @Nested
    class Creation {

        @Test
        void shouldKeepValues_whenCreatedFromRawValues() {
            Guest guest = Guest.of("Aria", "aria@example.com", "secret123!");

            assertEquals(USERNAME, guest.username());
            assertEquals(EMAIL, guest.email());
            assertEquals(PASSWORD, guest.plainPassword());
        }

        @Test
        void shouldThrowNullPointerException_whenUsernameIsNull() {
            assertThrows(NullPointerException.class, () -> new Guest(null, EMAIL, PASSWORD));
        }

        @Test
        void shouldThrowNullPointerException_whenEmailIsNull() {
            assertThrows(NullPointerException.class, () -> new Guest(USERNAME, null, PASSWORD));
        }

        @Test
        void shouldThrowNullPointerException_whenPasswordIsNull() {
            assertThrows(NullPointerException.class, () -> new Guest(USERNAME, EMAIL, null));
        }

        @Test
        void shouldThrowNullPointerException_whenRawEmailIsNull() {
            assertThrows(NullPointerException.class, () -> Guest.of("Aria", null, "secret123!"));
        }

        @Test
        void shouldThrowNullPointerException_whenRawPasswordIsNull() {
            assertThrows(NullPointerException.class, () -> Guest.of("Aria", "aria@example.com", null));
        }

        @Test
        void shouldNotExposePlainPassword_whenPrinted() {
            Guest guest = Guest.of("Aria", "aria@example.com", "secret123!");

            assertFalse(guest.toString().contains("secret123!"));
        }
    }

    @Nested
    class ConversionToPlayer {

        private RecordingPasswordHasher hasher;
        private Guest guest;

        @BeforeEach
        void setUp() {
            hasher = new RecordingPasswordHasher();
            guest = new Guest(USERNAME, EMAIL, PASSWORD);
        }

        @Test
        void shouldKeepUsernameAndEmail_whenConvertedToPlayer() {
            Player player = guest.toPlayer(hasher);

            assertEquals(USERNAME, player.username());
            assertEquals(EMAIL, player.email());
        }

        @Test
        void shouldHashGuestPassword_whenConvertedToPlayer() {
            guest.toPlayer(hasher);

            assertEquals(PASSWORD, hasher.received);
        }

        @Test
        void shouldStoreHasherOutput_whenConvertedToPlayer() {
            Player player = guest.toPlayer(hasher);

            assertEquals(HashedPassword.of("hashed_secret123!"), player.password());
        }

        @Test
        void shouldNotStorePlainPassword_whenConvertedToPlayer() {
            Player player = guest.toPlayer(hasher);

            assertNotEquals(PASSWORD.plain(), player.password().hashed());
        }

        @Test
        void shouldThrowNullPointerException_whenHasherIsNull() {
            assertThrows(NullPointerException.class, () -> guest.toPlayer(null));
        }
    }
}
