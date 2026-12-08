package com.example.fantasygame.api.module.lobby.application;

import com.example.fantasygame.api.module.lobby.model.valueobject.LobbyId;

public interface OpenLobbyUseCase {
    LobbyId open(OpenLobbyCommand cmd);
}
