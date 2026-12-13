package com.example.fantasygame.api.module.player.application;

import com.example.fantasygame.api.module.player.infrastructure.InMemoryPlayerRepository;
import com.example.fantasygame.api.module.player.model.PasswordHasher;
import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.exception.ProfileAccessDeniedException;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import com.example.fantasygame.api.shared.InMemoryEventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Detail rules of the view profile use case. The nominal case and the refusal of the feature are
 * covered by the acceptance tests (consultation_profil_joueur.feature).
 */
class PlayerServiceViewProfileTest {

    /** Not used by this use case. */
    private static final PasswordHasher UNUSED_HASHER = new PasswordHasher() {
        @Override
        public HashedPassword hash(PlainPassword plainPassword) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean verify(PlainPassword plainPassword, HashedPassword hashedPassword) {
            throw new UnsupportedOperationException();
        }
    };

    private PlayerService service;
    private Player aria;

    @BeforeEach
    void setUp() {
        var repository = new InMemoryPlayerRepository();
        service = new PlayerService(UNUSED_HASHER, repository, new InMemoryEventBus());
        aria = repository.save(Player.register(
                Username.of("Aria"), Email.of("aria@example.com"), HashedPassword.of("hashed_secret123!")));
    }

    @Test
    void shouldKeepTypedCase_whenViewingOwnProfile() {
        var view = service.view(new ViewPlayerProfileCommand(aria.id().value(), aria.id().value()));

        assertEquals(new PlayerProfileView(aria.id().value(), "Aria", "aria@example.com"), view);
    }

    @Test
    void shouldThrowProfileAccessDeniedException_whenRequestedPlayerDoesNotExist() {
        var cmd = new ViewPlayerProfileCommand(aria.id().value(), UUID.randomUUID());

        assertThrows(ProfileAccessDeniedException.class, () -> service.view(cmd));
    }

    @Test
    void shouldThrowNullPointerException_whenCommandIsNull() {
        assertThrows(NullPointerException.class, () -> service.view(null));
    }

    @Test
    void shouldThrowNullPointerException_whenRequesterIdIsNull() {
        var cmd = new ViewPlayerProfileCommand(null, aria.id().value());

        assertThrows(NullPointerException.class, () -> service.view(cmd));
    }

    @Test
    void shouldThrowNullPointerException_whenPlayerIdIsNull() {
        var cmd = new ViewPlayerProfileCommand(aria.id().value(), null);

        assertThrows(NullPointerException.class, () -> service.view(cmd));
    }
}
