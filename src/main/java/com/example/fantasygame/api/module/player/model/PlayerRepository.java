package com.example.fantasygame.api.module.player.model;

import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.Username;

public interface PlayerRepository {
    Player save(Player player);

    boolean existsByUsername(Username username);

    boolean existsByEmail(Email email);
}
