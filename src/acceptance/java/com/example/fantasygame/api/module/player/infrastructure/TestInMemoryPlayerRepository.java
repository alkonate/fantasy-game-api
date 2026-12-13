package com.example.fantasygame.api.module.player.infrastructure;


import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;
import com.example.fantasygame.api.module.player.model.valueobject.Username;

import java.util.Optional;

public class TestInMemoryPlayerRepository extends InMemoryPlayerRepository {

    public Optional<Player> findById(PlayerId id) {
        if (players.containsKey(id)) {
            return Optional.of(players.get(id));
        }
        return Optional.empty();
    }

    public Optional<Player> findByUsername(Username username) {
        return players.values().stream().filter(player -> player.username().equals(username)).findFirst();
    }

    public void clear() {
        players.clear();
    }
}
