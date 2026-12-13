package com.example.fantasygame.api.module.lobby.helper;

import com.example.fantasygame.api.module.lobby.model.Lobby;
import com.example.fantasygame.api.module.lobby.model.entity.Player;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyStatus;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;

import java.util.*;

public final class LobbyTestFixtures {

    private LobbyTestFixtures() {
    }

    public static Lobby anOpenLobby(LobbyId lobbyId, PlayerId hostId) {
        return aLobbyWithPlayers(lobbyId, hostId, List.of(hostId), LobbyStatus.OPEN);
    }

    public static Lobby aLobbyWithMember(
            LobbyId lobbyId,
            PlayerId hostId,
            PlayerId memberId,
            LobbyStatus status
    ) {
        Objects.requireNonNull(memberId, "memberId must not be null");
        return aLobbyWithPlayers(lobbyId, hostId, List.of(hostId, memberId), status);
    }

    public static Lobby aLobbyWithPlayers(
            LobbyId lobbyId,
            PlayerId hostId,
            List<PlayerId> playerIds,
            LobbyStatus status
    ) {
        Objects.requireNonNull(lobbyId, "lobbyId must not be null");
        Objects.requireNonNull(hostId, "hostId must not be null");
        Objects.requireNonNull(playerIds, "playerIds must not be null");
        Objects.requireNonNull(status, "status must not be null");

        Set<PlayerId> uniqueIds = new LinkedHashSet<>();
        uniqueIds.add(hostId);
        uniqueIds.addAll(playerIds);

        List<Player> players = uniqueIds.stream()
                .map(Player::of)
                .toList();

        return Lobby.restore()
                .withId(lobbyId)
                .hostedBy(hostId)
                .withPlayers(players)
                .status(status)
                .build();
    }

    public static Lobby anOpenLobbyWithPlayerCount(LobbyId lobbyId, PlayerId hostId, int playerCount) {
        return aLobbyWithPlayerCount(lobbyId, hostId, playerCount, LobbyStatus.OPEN);
    }

    public static Lobby aLobbyWithPlayerCount(LobbyId lobbyId, PlayerId hostId, int playerCount, LobbyStatus status) {
        if (playerCount < 1) {
            throw new IllegalArgumentException("playerCount must be at least 1");
        }

        List<PlayerId> playerIds = new ArrayList<>(playerCount);
        playerIds.add(hostId);
        while (playerIds.size() < playerCount) {
            playerIds.add(PlayerId.generate());
        }

        return aLobbyWithPlayers(lobbyId, hostId, playerIds, status);
    }

    public static LobbyStatus parseLobbyStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Invalid LobbyStatus in test scenario: " + status);
        }
        try {
            return LobbyStatus.valueOf(status.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid LobbyStatus in test scenario: " + status, e);
        }
    }
}
