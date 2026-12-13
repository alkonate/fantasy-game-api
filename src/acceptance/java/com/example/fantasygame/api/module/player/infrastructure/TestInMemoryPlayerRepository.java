package com.example.fantasygame.api.module.player.infrastructure;


import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.valueobject.Username;

import java.util.Optional;

public class TestInMemoryPlayerRepository extends InMemoryPlayerRepository {

    public Optional<Player> findByUsername(Username username) {
        return players.values().stream().filter(player -> player.username().equals(username)).findFirst();
    }

    public void clear() {
        players.clear();
    }
}
