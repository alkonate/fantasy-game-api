package com.example.fantasygame.api.module.player.application;

import com.example.fantasygame.api.module.player.infrastructure.InMemoryPlayerRepository;
import com.example.fantasygame.api.module.player.model.PasswordHasher;
import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.exception.InvalidCredentialsException;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import com.example.fantasygame.api.shared.InMemoryEventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Detail rules of the login use case. The nominal cases and the two refusals of the feature are
 * covered by the acceptance tests (connexion_joueur.feature).
 */
class PlayerServiceLoginTest {

    private static final String PASSWORD = "secret123!";

    /** Deterministic hasher: the hash of "x" is "hashed_x". */
    private static final PasswordHasher HASHER = new PasswordHasher() {
        @Override
        public HashedPassword hash(PlainPassword plainPassword) {
            return HashedPassword.of("hashed_" + plainPassword.plain());
        }

        @Override
        public boolean verify(PlainPassword plainPassword, HashedPassword hashedPassword) {
            return hash(plainPassword).equals(hashedPassword);
        }
    };

    private PlayerService service;
    private Player aria;

    @BeforeEach
    void setUp() {
        var repository = new InMemoryPlayerRepository();
        service = new PlayerService(HASHER, repository, new InMemoryEventBus());
        aria = repository.save(Player.register(
                Username.of("Aria"), Email.of("aria@example.com"), HASHER.hash(PlainPassword.of(PASSWORD))));
    }

    @Test
    void shouldReturnPlayerId_whenEmailDiffersOnlyByCase() {
        assertEquals(aria.id(), service.login(new LoginPlayerCommand("ARIA@Example.com", PASSWORD)));
    }

    @Test
    void shouldThrowInvalidCredentialsException_whenUsernameIsGivenInsteadOfEmail() {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginPlayerCommand("Aria", PASSWORD)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "aria", "aria@", "aria@example", "aria @example.com", "a@b@example.com"})
    void shouldThrowInvalidCredentialsException_whenEmailIsMalformed(String email) {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginPlayerCommand(email, PASSWORD)));
    }

    @Test
    void shouldThrowInvalidCredentialsException_whenPasswordIsTooShort() {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginPlayerCommand("aria@example.com", "short")));
    }

    @Test
    void shouldThrowSameMessage_whenEmailIsUnknownOrPasswordIsWrong() {
        var unknownEmail = assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginPlayerCommand("inconnu@example.com", PASSWORD)));
        var wrongPassword = assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginPlayerCommand("aria@example.com", "wrongPass99!")));

        assertEquals(unknownEmail.getMessage(), wrongPassword.getMessage());
    }

    @Test
    void shouldThrowNullPointerException_whenCommandIsNull() {
        assertThrows(NullPointerException.class, () -> service.login(null));
    }

    @Test
    void shouldThrowNullPointerException_whenEmailIsNull() {
        assertThrows(NullPointerException.class, () -> service.login(new LoginPlayerCommand(null, PASSWORD)));
    }

    @Test
    void shouldThrowNullPointerException_whenPasswordIsNull() {
        assertThrows(NullPointerException.class,
                () -> service.login(new LoginPlayerCommand("aria@example.com", null)));
    }
}
