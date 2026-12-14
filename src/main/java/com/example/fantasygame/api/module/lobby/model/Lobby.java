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
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Lobby {

    public static final int MAX_PLAYERS = 4;

    @Getter
    private final LobbyId id;
    @Getter
    private final PlayerId hostId;
    private final List<Player> players;
    @Getter
    private LobbyStatus status;

    private Lobby(LobbyId id, PlayerId hostId, List<Player> players, LobbyStatus status) {
        this.id = Objects.requireNonNull(id, "Lobby id is required");
        this.hostId = Objects.requireNonNull(hostId, "Host id is required");
        this.status = Objects.requireNonNull(status, "Lobby status is required");
        this.players = new ArrayList<>(Objects.requireNonNull(players, "Players list is required"));
    }

    public static Lobby open(PlayerId hostId) {
        Objects.requireNonNull(hostId, "Host id is required");
        return new Lobby(
                LobbyId.generate(),
                hostId,
                List.of(Player.of(hostId)),
                LobbyStatus.OPEN
        );
    }

    public static Builder restore() {
        return new Builder();
    }

    public void join(PlayerId playerId) {
        Objects.requireNonNull(playerId, "Player id is required");

        if (status != LobbyStatus.OPEN) {
            throw new LobbyNotOpenException(id);
        }

        if (hasPlayer(playerId)) {
            throw new PlayerInLobbyOrMatchException(playerId);
        }

        if (isFull()) {
            throw new LobbyFullException(id);
        }

        players.add(Player.of(playerId));
    }

    /** A member chooses one of their heroes; a new choice replaces the previous one. */
    public void chooseHero(PlayerId playerId, HeroId heroId) {
        Objects.requireNonNull(playerId, "Player id is required");
        Objects.requireNonNull(heroId, "Hero id is required");

        if (status != LobbyStatus.OPEN) {
            throw new LobbyNotOpenException(id);
        }

        Player member = players.stream()
                .filter(player -> player.getId().equals(playerId))
                .findFirst()
                .orElseThrow(() -> new PlayerNotInLobbyException(id, playerId));
        member.chooseHero(heroId);
    }

    /**
     * The host freezes the team before the game starts: only an open lobby can be locked,
     * and only once every member has chosen a hero.
     */
    public void lock(PlayerId requesterId) {
        Objects.requireNonNull(requesterId, "Player id is required");

        if (!hostId.equals(requesterId)) {
            throw new NotLobbyHostException(id, requesterId);
        }

        if (status != LobbyStatus.OPEN) {
            throw new LobbyNotOpenException(id);
        }

        if (players.stream().anyMatch(player -> player.getSelectedHero().isEmpty())) {
            throw new HeroNotChosenException(id);
        }

        status = LobbyStatus.LOCKED;
    }

    public boolean hasPlayer(PlayerId playerId) {
        Objects.requireNonNull(playerId, "Player id is required");
        return players.stream()
                .anyMatch(player -> player.getId().equals(playerId));
    }

    /** A lobby can be joined only while it is open and has room left. */
    public boolean isJoinable() {
        return status == LobbyStatus.OPEN && !isFull();
    }

    private boolean isFull() {
        return players.size() >= MAX_PLAYERS;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public boolean isClosed() {
        return status.equals(LobbyStatus.CLOSED);
    }

    public static class Builder {
        private LobbyId id;
        private PlayerId hostId;
        private final List<Player> players = new ArrayList<>();
        private LobbyStatus status;

        public Builder withId(LobbyId id) {
            this.id = id;
            return this;
        }

        public Builder hostedBy(PlayerId hostId) {
            this.hostId = hostId;
            return this;
        }

        public Builder withPlayer(Player player) {
            Objects.requireNonNull(player, "Player is required");
            this.players.add(player);
            return this;
        }

        public Builder withPlayers(List<Player> players) {
            Objects.requireNonNull(players, "Players list is required");
            this.players.clear();
            this.players.addAll(players);
            return this;
        }

        public Builder status(LobbyStatus status) {
            this.status = status;
            return this;
        }

        public Lobby build() {
            return new Lobby(id, hostId, players, status);
        }
    }
}