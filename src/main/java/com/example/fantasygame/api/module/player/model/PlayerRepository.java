package com.example.fantasygame.api.module.player.model;

import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.Username;

import java.util.Optional;

public interface PlayerRepository {
    Player save(Player player);

    Optional<Player> findWithUsernameOrEmail(Username username, Email email);
}
