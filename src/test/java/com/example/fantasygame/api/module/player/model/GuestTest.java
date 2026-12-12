package com.example.fantasygame.api.module.player.model;

import com.example.fantasygame.api.module.player.application.PasswordHasher;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GuestTest {

    private static final PasswordHasher TEST_HASHER = new PasswordHasher() {
        @Override
        public HashedPassword hash(PlainPassword plainPassword) {
            return HashedPassword.of("hashed_" + plainPassword.plain());
        }

        @Override
        public boolean verify(PlainPassword plainPassword, HashedPassword hashedPassword) {
            return false;
        }
    };

    @Nested
    class Creation {

        @Test
        void createsGuestFromRawValues() {
            Guest guest = Guest.of("Aria", "aria@example.com", "secret123!");

            assertEquals(Username.of("Aria"), guest.username());
            assertEquals(Email.of("aria@example.com"), guest.email());
            assertEquals(PlainPassword.of("secret123!"), guest.plainPassword());
        }

        @Test
        void rejectsNullArguments() {
            Username username = Username.of("Aria");
            Email email = Email.of("aria@example.com");
            PlainPassword rawPassword = PlainPassword.of("secret123!");

            assertThrows(NullPointerException.class, () -> new Guest(null, email, rawPassword));
            assertThrows(NullPointerException.class, () -> new Guest(username, null, rawPassword));
            assertThrows(NullPointerException.class, () -> new Guest(username, email, null));
        }
    }

    @Nested
    class ConversionToPlayer {

        @Test
        void convertsGuestIntoPlayerWithHashedPasswordAndGeneratedId() {
            Guest guest = Guest.of("Aria", "aria@example.com", "secret123!");

            Player player = guest.toPlayer(TEST_HASHER);

            assertNotNull(player.id());
            assertEquals(Username.of("Aria"), player.username());
            assertEquals(Email.of("aria@example.com"), player.email());
            assertEquals(HashedPassword.of("hashed_secret123!"), player.password());
        }

        @Test
        void rejectsNullPasswordHasherOnConversion() {
            Guest guest = Guest.of("Aria", "aria@example.com", "secret123!");

            assertThrows(NullPointerException.class, () -> guest.toPlayer(null));
        }
    }
}
