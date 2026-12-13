package com.example.fantasygame.api.module.player.infrastructure;

import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryPlayerRepositoryTest {

    private InMemoryPlayerRepository repository;
    private Player aria;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPlayerRepository();
        aria = repository.save(Player.register(
                Username.of("Aria"), Email.of("aria@example.com"), HashedPassword.of("hashed_secret123!")));
    }

    @Nested
    class FindByEmail {

        @Test
        void shouldFindPlayer_whenEmailMatches() {
            assertEquals(aria, repository.findByEmail(Email.of("aria@example.com")).orElseThrow());
        }

        @Test
        void shouldFindPlayer_whenEmailDiffersOnlyByCase() {
            assertEquals(aria, repository.findByEmail(Email.of("ARIA@Example.com")).orElseThrow());
        }

        @Test
        void shouldReturnEmpty_whenEmailIsUnknown() {
            assertTrue(repository.findByEmail(Email.of("bob@example.com")).isEmpty());
        }
    }

    @Nested
    class FindById {

        @Test
        void shouldFindPlayer_whenIdMatches() {
            assertEquals(aria, repository.findById(aria.id()).orElseThrow());
        }

        @Test
        void shouldReturnEmpty_whenIdIsUnknown() {
            assertTrue(repository.findById(PlayerId.generate()).isEmpty());
        }
    }
}
