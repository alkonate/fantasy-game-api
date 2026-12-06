package com.example.fantasygame.api.module.lobby.infrastructure;

import com.example.fantasygame.api.module.lobby.application.MatchGateway;
import com.example.fantasygame.api.module.lobby.model.valueobject.PlayerId;

public class MatchServiceGateway implements MatchGateway {
    @Override
    public boolean isInLiveMatch(PlayerId playerId) {
        // todo
        return false;
    }
}
