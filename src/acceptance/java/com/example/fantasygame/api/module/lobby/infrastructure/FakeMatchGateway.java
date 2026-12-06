package com.example.fantasygame.api.module.lobby.infrastructure;

import com.example.fantasygame.api.module.lobby.application.MatchGateway;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;

import java.util.HashSet;
import java.util.Set;

public final class FakeMatchGateway implements MatchGateway {
    private final Set<PlayerId> playersInLiveMatch = new HashSet<>();

    public void markPlayerInMatch(PlayerId playerId) {
        playersInLiveMatch.add(playerId);
    }

    public void clear() {
        playersInLiveMatch.clear();
    }

    @Override
    public boolean isInLiveMatch(PlayerId playerId) {
        return playersInLiveMatch.contains(playerId);
    }
}
