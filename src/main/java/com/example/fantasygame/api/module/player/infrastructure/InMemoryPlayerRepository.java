package com.example.fantasygame.api.module.player.infrastructure;

import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.PlayerRepository;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;
import com.example.fantasygame.api.module.player.model.valueobject.Username;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryPlayerRepository implements PlayerRepository {
    protected final Map<PlayerId, Player> players = new HashMap<>();

    @Override
    public Player save(Player player) {
        players.put(player.id(), player);
        return player;
    }

    // Username and Email equality is case-insensitive (carried by the value objects).
    @Override
    public boolean existsByUsername(Username username) {
        return players.values().stream().anyMatch(player -> player.username().equals(username));
    }

    @Override
    public boolean existsByEmail(Email email) {
        return players.values().stream().anyMatch(player -> player.email().equals(email));
    }

    @Override
    public Optional<Player> findByEmail(Email email) {
        return players.values().stream().filter(player -> player.email().equals(email)).findFirst();
    }

    @Override
    public Optional<Player> findById(PlayerId id) {
        return Optional.ofNullable(players.get(id));
    }
}
