package com.example.fantasygame.api.module.lobby.application;

public interface ViewLobbyDetailsUseCase {
    /** Details of a lobby, for one of its members only. */
    LobbyDetails viewDetails(ViewLobbyDetailsCommand cmd);
}
