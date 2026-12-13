package com.example.fantasygame.api.module.player.model;

import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;
import com.example.fantasygame.api.module.player.model.valueobject.Username;

import java.util.Optional;

public interface PlayerRepository {
    Player save(Player player);

    boolean existsByUsername(Username username);

    boolean existsByEmail(Email email);

    Optional<Player> findByEmail(Email email);

    Optional<Player> findById(PlayerId id);
}
