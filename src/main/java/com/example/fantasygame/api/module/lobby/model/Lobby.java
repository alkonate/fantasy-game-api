package com.example.fantasygame.api.module.lobby.model;

import com.example.fantasygame.api.module.lobby.model.entity.Player;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;
import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyStatus;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Lobby {

    public static final int MAX_PLAYERS = 4;
    @Getter
    private final LobbyId id;
    @Getter
    private final PlayerId hostId;
    @Getter
    private final List<Player> players;   // join order, host first
    @Getter
    private final LobbyStatus status;

    private Lobby( PlayerId hostId) {
        this.id = LobbyId.generate();
        this.hostId = hostId;
        this.players = List.of(Player.of(hostId));
        this.status = LobbyStatus.OPEN;
    }

    public static Lobby open(PlayerId hostId) {
        Objects.requireNonNull(hostId);
        return new Lobby(hostId);
    }

    private Lobby(RestoreBuilder builder) {
        this.id = Objects.requireNonNull(builder.id, "Lobby id is required");
        this.hostId = Objects.requireNonNull(builder.hostId, "Host id is required");
        this.status = Objects.requireNonNull(builder.status, "Lobby status is required");
        this.players = List.copyOf(builder.players);
    }

    public static RestoreBuilder restore() {
        return new RestoreBuilder();
    }

    public boolean hasPlayer(PlayerId playerId) {
        Objects.requireNonNull(playerId, "Player id is required");
        return players.stream()
                .anyMatch(player -> player.getId().equals(playerId));
    }

    public static final class RestoreBuilder {
        private LobbyId id;
        private PlayerId hostId;
        private final List<Player> players = new ArrayList<>();
        private LobbyStatus status;

        private RestoreBuilder() {}

        public RestoreBuilder withId(LobbyId id) {
            this.id = id;
            return this;
        }

        public RestoreBuilder hostedBy(PlayerId hostId) {
            this.hostId = hostId;
            return this;
        }

        public RestoreBuilder withPlayer(Player player) {
            this.players.add(Objects.requireNonNull(player));
            return this;
        }

        public RestoreBuilder withPlayers(List<Player> players) {
            this.players.clear();
            this.players.addAll(Objects.requireNonNull(players));
            return this;
        }

        public RestoreBuilder status(LobbyStatus status) {
            this.status = status;
            return this;
        }

        public Lobby build() {
            return new Lobby(this);
        }
    }



    @Override public boolean equals(Object o) {
        return o instanceof Lobby other && id.equals(other.id);
    }
    @Override public int hashCode() { return id.hashCode(); }
}
