package com.example.fantasygame.api.module.lobby.model;

import com.example.fantasygame.api.module.lobby.model.exception.PlayerInLobbyOrMatchException;
import com.example.fantasygame.api.module.lobby.model.entity.Player;
import com.example.fantasygame.api.module.lobby.model.exception.HeroNotChosenException;
import com.example.fantasygame.api.module.lobby.model.exception.LobbyFullException;
import com.example.fantasygame.api.module.lobby.model.exception.NotLobbyHostException;
import com.example.fantasygame.api.module.lobby.model.exception.LobbyNotOpenException;
import com.example.fantasygame.api.module.lobby.model.exception.PlayerNotInLobbyException;
import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyStatus;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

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
            assertEquals(1, lobby.getPlayers().size());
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
    class Join {

        @Test
        void shouldAddPlayerWhenLobbyIsOpen() {
            PlayerId hostId = PlayerId.generate();
            PlayerId joiningPlayerId = PlayerId.generate();

            Lobby lobby = Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(hostId)
                    .withPlayers(List.of(Player.of(hostId)))
                    .status(LobbyStatus.OPEN)
                    .build();

            lobby.join(joiningPlayerId);

            assertTrue(lobby.hasPlayer(joiningPlayerId));
            assertEquals(2, lobby.getPlayers().size());
        }

        @Test
        void shouldFailWhenJoiningPlayerIdIsNull() {
            PlayerId hostId = PlayerId.generate();
            Lobby lobby = Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(hostId)
                    .withPlayers(List.of(Player.of(hostId)))
                    .status(LobbyStatus.OPEN)
                    .build();

            assertThrows(NullPointerException.class, () -> lobby.join(null));
        }

        @Test
        void shouldFailWhenPlayerIsAlreadyInLobby() {
            PlayerId hostId = PlayerId.generate();
            Lobby lobby = Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(hostId)
                    .withPlayers(List.of(Player.of(hostId)))
                    .status(LobbyStatus.OPEN)
                    .build();

            var exception = assertThrows(
                    PlayerInLobbyOrMatchException.class,
                    () -> lobby.join(hostId)
            );

            assertEquals(hostId, exception.getPlayerId());
        }

        @Test
        void shouldFailWhenLobbyIsNotOpen() {
            LobbyId lobbyId = LobbyId.generate();
            PlayerId hostId = PlayerId.generate();
            PlayerId joiningPlayerId = PlayerId.generate();

            Lobby closedLobby = Lobby.restore()
                    .withId(lobbyId)
                    .hostedBy(hostId)
                    .withPlayers(List.of(Player.of(hostId)))
                    .status(LobbyStatus.CLOSED)
                    .build();

            LobbyNotOpenException exception = assertThrows(
                    LobbyNotOpenException.class,
                    () -> closedLobby.join(joiningPlayerId)
            );

            assertEquals(lobbyId, exception.getLobbyId());
        }

        @Test
        void shouldFailWhenLobbyIsFull() {
            LobbyId lobbyId = LobbyId.generate();
            PlayerId hostId = PlayerId.generate();
            PlayerId player2Id = PlayerId.generate();
            PlayerId player3Id = PlayerId.generate();
            PlayerId player4Id = PlayerId.generate();
            PlayerId fifthPlayerId = PlayerId.generate();

            Lobby fullLobby = Lobby.restore()
                    .withId(lobbyId)
                    .hostedBy(hostId)
                    .withPlayers(List.of(
                            Player.of(hostId),
                            Player.of(player2Id),
                            Player.of(player3Id),
                            Player.of(player4Id)
                    ))
                    .status(LobbyStatus.OPEN)
                    .build();

            LobbyFullException exception = assertThrows(
                    LobbyFullException.class,
                    () -> fullLobby.join(fifthPlayerId)
            );

            assertEquals(lobbyId, exception.getLobbyId());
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

    @Nested
    class Close {

        @Test
        void shouldBeTrueWhenLobbyIsClosed() {
            var hostId = PlayerId.generate();
            Lobby lobby =Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(hostId)
                    .withPlayers(List.of(Player.of(hostId)))
                    .status(LobbyStatus.CLOSED)
                    .build();
            assertTrue(lobby.isClosed(),"Should be closed");
        }

        @ParameterizedTest
        @EnumSource(value = LobbyStatus.class, names = {"OPEN", "LOCKED"})
        void shouldBeFalseWhenLobbyIsNotClosed(LobbyStatus status) {
            var hostId = PlayerId.generate();
            Lobby lobby = Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(hostId)
                    .withPlayers(List.of(Player.of(hostId)))
                    .status(status)
                    .build();

            assertFalse(lobby.isClosed(), "Should not be closed when status is " + status);
        }
    }

    @Nested
    class Joinable {

        private Lobby lobbyWith(int playerCount, LobbyStatus status) {
            var hostId = PlayerId.generate();
            List<Player> players = new ArrayList<>();
            players.add(Player.of(hostId));
            while (players.size() < playerCount) {
                players.add(Player.of(PlayerId.generate()));
            }
            return Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(hostId)
                    .withPlayers(players)
                    .status(status)
                    .build();
        }

        @Test
        void shouldBeJoinable_whenOpenWithThreePlayers() {
            assertTrue(lobbyWith(3, LobbyStatus.OPEN).isJoinable());
        }

        @Test
        void shouldNotBeJoinable_whenOpenWithFourPlayers() {
            assertFalse(lobbyWith(4, LobbyStatus.OPEN).isJoinable());
        }

        @ParameterizedTest
        @EnumSource(value = LobbyStatus.class, names = {"LOCKED", "CLOSED"})
        void shouldNotBeJoinable_whenNotOpen(LobbyStatus status) {
            assertFalse(lobbyWith(1, status).isJoinable());
        }
    }

    @Nested
    class ChooseHero {

        private final PlayerId hostId = PlayerId.generate();
        private final PlayerId memberId = PlayerId.generate();

        private Lobby lobby(LobbyStatus status, Player... members) {
            List<Player> players = new ArrayList<>();
            players.add(Player.of(hostId));
            players.addAll(List.of(members));
            return Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(hostId)
                    .withPlayers(players)
                    .status(status)
                    .build();
        }

        private HeroId selectedHeroOf(Lobby lobby, PlayerId playerId) {
            return lobby.getPlayers().stream()
                    .filter(player -> player.getId().equals(playerId))
                    .findFirst().orElseThrow()
                    .getSelectedHero().orElseThrow();
        }

        @Test
        void shouldRecordChosenHero_whenMemberChoosesInOpenLobby() {
            Lobby lobby = lobby(LobbyStatus.OPEN, Player.of(memberId));
            HeroId heroId = HeroId.generate();

            lobby.chooseHero(memberId, heroId);

            assertEquals(heroId, selectedHeroOf(lobby, memberId));
        }

        @Test
        void shouldReplacePreviousHero_whenMemberChoosesAgain() {
            Lobby lobby = lobby(LobbyStatus.OPEN, Player.withHero(memberId, HeroId.generate()));
            HeroId newHeroId = HeroId.generate();

            lobby.chooseHero(memberId, newHeroId);

            assertEquals(newHeroId, selectedHeroOf(lobby, memberId));
        }

        @Test
        void shouldNotChangeOtherMembers_whenMemberChoosesHero() {
            Lobby lobby = lobby(LobbyStatus.OPEN, Player.of(memberId));

            lobby.chooseHero(memberId, HeroId.generate());

            assertTrue(lobby.getPlayers().get(0).getSelectedHero().isEmpty());
        }

        @Test
        void shouldFail_whenPlayerIsNotMember() {
            Lobby lobby = lobby(LobbyStatus.OPEN);
            PlayerId outsiderId = PlayerId.generate();

            var ex = assertThrows(PlayerNotInLobbyException.class,
                    () -> lobby.chooseHero(outsiderId, HeroId.generate()));

            assertEquals(new PlayerNotInLobbyException(lobby.getId(), outsiderId), ex);
        }

        @ParameterizedTest
        @EnumSource(value = LobbyStatus.class, names = {"LOCKED", "CLOSED"})
        void shouldFail_whenLobbyIsNotOpen(LobbyStatus status) {
            Lobby lobby = lobby(status, Player.of(memberId));

            assertThrows(LobbyNotOpenException.class, () -> lobby.chooseHero(memberId, HeroId.generate()));
        }

        @Test
        void shouldFail_whenHeroIdIsNull() {
            Lobby lobby = lobby(LobbyStatus.OPEN, Player.of(memberId));

            assertThrows(NullPointerException.class, () -> lobby.chooseHero(memberId, null));
        }
    }

    @Nested
    class Lock {

        private final PlayerId hostId = PlayerId.generate();
        private final PlayerId memberId = PlayerId.generate();

        private Lobby lobby(LobbyStatus status, Player... members) {
            List<Player> players = new ArrayList<>();
            players.add(Player.withHero(hostId, HeroId.generate()));
            players.addAll(List.of(members));
            return Lobby.restore()
                    .withId(LobbyId.generate())
                    .hostedBy(hostId)
                    .withPlayers(players)
                    .status(status)
                    .build();
        }

        @Test
        void shouldLockLobby_whenHostLocksOpenLobbyWhereEveryMemberChoseAHero() {
            Lobby lobby = lobby(LobbyStatus.OPEN, Player.withHero(memberId, HeroId.generate()));

            lobby.lock(hostId);

            assertEquals(LobbyStatus.LOCKED, lobby.getStatus());
        }

        @Test
        void shouldLockLobby_whenHostIsAloneWithAHero() {
            Lobby lobby = lobby(LobbyStatus.OPEN);

            lobby.lock(hostId);

            assertEquals(LobbyStatus.LOCKED, lobby.getStatus());
        }

        @Test
        void shouldRefuse_whenRequesterIsNotTheHost() {
            Lobby lobby = lobby(LobbyStatus.OPEN, Player.withHero(memberId, HeroId.generate()));

            var ex = assertThrows(NotLobbyHostException.class, () -> lobby.lock(memberId));

            assertEquals(new NotLobbyHostException(lobby.getId(), memberId), ex);
            assertEquals(LobbyStatus.OPEN, lobby.getStatus());
        }

        @ParameterizedTest
        @EnumSource(value = LobbyStatus.class, names = {"LOCKED", "CLOSED"})
        void shouldRefuse_whenLobbyIsNotOpen(LobbyStatus status) {
            Lobby lobby = lobby(status);

            assertThrows(LobbyNotOpenException.class, () -> lobby.lock(hostId));
            assertEquals(status, lobby.getStatus());
        }

        @Test
        void shouldRefuse_whenAMemberHasNotChosenAHero() {
            Lobby lobby = lobby(LobbyStatus.OPEN, Player.of(memberId));

            var ex = assertThrows(HeroNotChosenException.class, () -> lobby.lock(hostId));

            assertEquals(new HeroNotChosenException(lobby.getId()), ex);
            assertEquals(LobbyStatus.OPEN, lobby.getStatus());
        }

        @Test
        void shouldFail_whenRequesterIsNull() {
            Lobby lobby = lobby(LobbyStatus.OPEN);

            assertThrows(NullPointerException.class, () -> lobby.lock(null));
        }
    }
}
