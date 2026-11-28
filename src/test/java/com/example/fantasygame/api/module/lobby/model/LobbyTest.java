package com.example.fantasygame.api.module.lobby.model;

import com.example.fantasygame.api.module.lobby.model.entity.Player;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyStatus;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LobbyTest {

    @Nested
    class Open {
        @Test
        void shouldOpenLobbyWithGeneratedIdAndOpenStatus() {
            PlayerId hostId = PlayerId.generate();

            Lobby lobby = Lobby.open(hostId);

            assertNotNull(lobby.getId());
            assertEquals(hostId, lobby.getHostId());
            assertEquals(LobbyStatus.OPEN, lobby.getStatus());
            assertEquals(1,lobby.getPlayers().size());
        }

        @Test
        void shouldGenerateUniqueIdsForEachOpenedLobby() {
            PlayerId hostId = PlayerId.generate();

            Lobby first = Lobby.open(hostId);
            Lobby second = Lobby.open(hostId);

            assertNotEquals(first.getId(), second.getId());
        }

        @Test
        void shouldFailWhenHostIdIsNull() {
            assertThrows(NullPointerException.class, () -> Lobby.open(null));
        }
    }

    @Nested
    class Restore {
        @Test
        void shouldRestoreLobbyWithAllProvidedFields() {
            LobbyId lobbyId = LobbyId.generate();
            PlayerId hostId = PlayerId.generate();
            PlayerId otherPlayerId = PlayerId.generate();
            List<Player> players = List.of(
                    Player.of(hostId),
                    Player.of(otherPlayerId)
            );

            Lobby restored = Lobby.restore()
                    .withId(lobbyId)
                    .hostedBy(hostId)
                    .withPlayers(players)
                    .status(LobbyStatus.OPEN)
                    .build();

            assertNotNull(restored);
            assertEquals(lobbyId, restored.getId());
            assertEquals(hostId, restored.getHostId());
            assertEquals(LobbyStatus.OPEN, restored.getStatus());
            assertEquals(2, restored.getPlayers().size());
            assertTrue(restored.getPlayers().containsAll(players));
        }

        @Test
        void shouldAllowAddingPlayersIndividually() {
            LobbyId lobbyId = LobbyId.generate();
            PlayerId hostId = PlayerId.generate();
            Player member = Player.of(PlayerId.generate());

            Lobby restored = Lobby.restore()
                    .withId(lobbyId)
                    .hostedBy(hostId)
                    .withPlayer(Player.of(hostId))
                    .withPlayer(member)
                    .status(LobbyStatus.OPEN)
                    .build();

            assertEquals(2, restored.getPlayers().size());
        }

        @Test
        void shouldExposeImmutablePlayersList() {
            LobbyId lobbyId = LobbyId.generate();
            PlayerId hostId = PlayerId.generate();
            List<Player> mutableSource = new ArrayList<>(List.of(Player.of(hostId)));

            Lobby restored = Lobby.restore()
                    .withId(lobbyId)
                    .hostedBy(hostId)
                    .withPlayers(mutableSource)
                    .status(LobbyStatus.OPEN)
                    .build();

            mutableSource.clear();
            assertEquals(1, restored.getPlayers().size());
            assertThrows(UnsupportedOperationException.class,
                    () -> restored.getPlayers().add(Player.of(PlayerId.generate())));
        }

        @Test
        void shouldFailWhenLobbyIdIsMissing() {
            PlayerId hostId = PlayerId.generate();

            assertThrows(NullPointerException.class, () -> Lobby.restore()
                    .hostedBy(hostId)
                    .status(LobbyStatus.OPEN)
                    .build());
        }

        @Test
        void shouldFailWhenHostIdIsMissing() {
            LobbyId lobbyId = LobbyId.generate();

            assertThrows(NullPointerException.class, () -> Lobby.restore()
                    .withId(lobbyId)
                    .status(LobbyStatus.OPEN)
                    .build());
        }

        @Test
        void shouldFailWhenStatusIsMissing() {
            LobbyId lobbyId = LobbyId.generate();
            PlayerId hostId = PlayerId.generate();

            assertThrows(NullPointerException.class, () -> Lobby.restore()
                    .withId(lobbyId)
                    .hostedBy(hostId)
                    .build());
        }
    }

    @Nested
    class HasPlayer {

        @Test
        void shouldReturnTrueWhenPlayerIsInLobby() {
            PlayerId hostId = PlayerId.generate();
            PlayerId memberId = PlayerId.generate();

            Lobby lobby = Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(hostId)
                    .withPlayers(List.of(
                            Player.of(hostId),
                            Player.of(memberId)
                    ))
                    .status(LobbyStatus.OPEN)
                    .build();

            assertTrue(lobby.hasPlayer(memberId));
        }

        @Test
        void shouldReturnFalseWhenPlayerIsNotInLobby() {
            PlayerId hostId = PlayerId.generate();
            PlayerId outsiderId = PlayerId.generate();

            Lobby lobby = Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(hostId)
                    .withPlayers(List.of(Player.of(hostId)))
                    .status(LobbyStatus.OPEN)
                    .build();

            assertFalse(lobby.hasPlayer(outsiderId));
        }

        @Test
        void shouldReturnFalseWhenLobbyHasNoPlayers() {
            PlayerId hostId = PlayerId.generate();

            Lobby lobby = Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(hostId)
                    .status(LobbyStatus.OPEN)
                    .build();

            assertFalse(lobby.hasPlayer(hostId));
        }

        @Test
        void shouldFailWhenPlayerIdIsNull() {
            Lobby lobby = Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(PlayerId.generate())
                    .status(LobbyStatus.OPEN)
                    .build();

            assertThrows(NullPointerException.class, () -> lobby.hasPlayer(null));
        }
    }

}