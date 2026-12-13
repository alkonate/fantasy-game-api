package com.example.fantasygame.api.module.player.context;


import com.example.fantasygame.api.module.player.application.PlayerProfileView;
import com.example.fantasygame.api.module.player.application.PlayerService;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;
import com.example.fantasygame.api.module.player.infrastructure.FakePasswordHasher;
import com.example.fantasygame.api.module.player.infrastructure.TestInMemoryPlayerRepository;
import com.example.fantasygame.api.module.player.infrastructure.TestInMemoryEventBus;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import lombok.Getter;
import lombok.Setter;

import java.util.Optional;

public class CucumberPlayerContext {

    @Getter
    private final TestInMemoryPlayerRepository repository;
    @Getter
    private final TestInMemoryEventBus eventBus;
    @Getter
    private final FakePasswordHasher passwordHasher;
    @Getter
    private final PlayerService service;

    @Setter @Getter
    private PlayerId targetPlayerId;
    @Getter @Setter
    private PlainPassword plainPassword;
    @Getter @Setter
    private Email email;
    @Getter @Setter
    private Username username;
    @Getter @Setter
    private PlayerProfileView profileView;
    private RuntimeException caughtException;

    public CucumberPlayerContext(TestInMemoryPlayerRepository repository, TestInMemoryEventBus eventBus, FakePasswordHasher passwordHasher, PlayerService service) {
        this.repository = repository;
        this.eventBus = eventBus;
        this.passwordHasher = passwordHasher;
        this.service = service;
    }

    public void prepare(Runnable action) {
        action.run();
    }

    public void execute(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            this.caughtException = ex;
        }
    }

    public Optional<RuntimeException> getCaughtException() {
        return Optional.ofNullable(caughtException);
    }

    public void reset() {
        this.caughtException = null;
        this.email = null;
        this.plainPassword = null;
        this.targetPlayerId = null;
        this.username = null;
        this.profileView = null;
    }
}
