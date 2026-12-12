package com.example.fantasygame.api.module.player.application;


import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;

public interface CreatePlayerAccountUseCase {
    PlayerId create(CreatePlayerAccountCommand cmd);
}
