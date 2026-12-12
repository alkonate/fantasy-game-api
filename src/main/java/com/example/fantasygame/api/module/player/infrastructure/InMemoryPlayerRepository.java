package com.example.fantasygame.api.module.player.infrastructure;

import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.PlayerRepository;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;
import com.example.fantasygame.api.module.player.model.valueobject.Username;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryPlayerRepository implements PlayerRepository {
    protected final Map<PlayerId, Player> players = new HashMap<>();
    @Override
    public Player save(Player player) {
        players.put(player.id(),player);
        return player;
    }

    @Override
    public Optional<Player> findWithUsernameOrEmail(Username username, Email email) {
        String targetUsername = username == null ? null : username.value().toLowerCase(Locale.ROOT);
        String targetEmail = email == null ? null : email.value().toLowerCase(Locale.ROOT);

        if (targetUsername == null && targetEmail == null) {
            return Optional.empty();
        }

        return players.values().stream()
                .filter(player -> matchesUsername(player, targetUsername) || matchesEmail(player, targetEmail))
                .findFirst();
    }

    private boolean matchesUsername(Player player, String targetUsername) {
        return player.username().value().toLowerCase(Locale.ROOT).equals(targetUsername);
    }

    private boolean matchesEmail(Player player, String targetEmail) {
        return player.email().value().toLowerCase(Locale.ROOT).equals(targetEmail);
    }

}
