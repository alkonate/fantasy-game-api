package com.example.fantasygame.api.module.lobby.application;

import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.entity.Player;
import com.example.fantasygame.api.module.lobby.model.valueobject.HeroId;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Read model of a lobby for its members. Only identifiers: nothing from the player profile
 * or from the hero characteristics is exposed.
 */
public record LobbyDetails(UUID lobbyId, UUID hostId, String status, List<Member> members) {

    public LobbyDetails {
        members = List.copyOf(members);
    }

    /** @param heroId selected hero profile, {@code null} while the member has not chosen one */
    public record Member(UUID playerId, UUID heroId) {
    }

    public static LobbyDetails of(Lobby lobby) {
        Objects.requireNonNull(lobby, "lobby must not be null");
        return new LobbyDetails(
                lobby.getId().value(),
                lobby.getHostId().value(),
                lobby.getStatus().name(),
                lobby.getPlayers().stream().map(LobbyDetails::memberOf).toList());
    }

    private static Member memberOf(Player player) {
        return new Member(
                player.getId().value(),
                player.getSelectedHero().map(HeroId::value).orElse(null));
    }
}
