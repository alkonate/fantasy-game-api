package com.example.fantasygame.api.module.lobby.application;

import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.entity.Player;
import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyStatus;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LobbyDetailsTest {

    private static Lobby lobbyWith(LobbyId lobbyId, PlayerId hostId, LobbyStatus status, List<Player> players) {
        return Lobby.restore().withId(lobbyId).hostedBy(hostId).withPlayers(players).status(status).build();
    }

    @Test
    void shouldExposeLobbyIdHostAndStatus_whenBuiltFromLobby() {
        LobbyId lobbyId = LobbyId.generate();
        PlayerId hostId = PlayerId.generate();

        LobbyDetails details = LobbyDetails.of(lobbyWith(lobbyId, hostId, LobbyStatus.LOCKED, List.of(Player.of(hostId))));

        assertEquals(lobbyId.value(), details.lobbyId());
        assertEquals(hostId.value(), details.hostId());
        assertEquals("LOCKED", details.status());
    }

    @Test
    void shouldExposeSelectedHeroId_whenMemberHasChosenAHero() {
        PlayerId hostId = PlayerId.generate();
        HeroId heroId = HeroId.generate();

        LobbyDetails details = LobbyDetails.of(lobbyWith(
                LobbyId.generate(), hostId, LobbyStatus.OPEN, List.of(Player.withHero(hostId, heroId))));

        assertEquals(List.of(new LobbyDetails.Member(hostId.value(), heroId.value())), details.members());
    }

    @Test
    void shouldHaveNoHeroId_whenMemberHasNotChosenAHero() {
        PlayerId hostId = PlayerId.generate();

        LobbyDetails details = LobbyDetails.of(lobbyWith(
                LobbyId.generate(), hostId, LobbyStatus.OPEN, List.of(Player.of(hostId))));

        assertNull(details.members().get(0).heroId());
    }
}
