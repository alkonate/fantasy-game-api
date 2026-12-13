package com.example.fantasygame.api.module.lobby.application;

import java.util.List;

public interface ListOpenLobbiesUseCase {
    /** Lobbies a player can join: open and not full. Order is not specified. */
    List<LobbySummary> listOpen();
}
