package com.example.fantasygame.api.module.player.application;

import com.example.fantasygame.api.module.player.model.exception.EmailAlreadyExistsException;
import com.example.fantasygame.api.module.player.model.exception.UsernameAlreadyExistsException;
import com.example.fantasygame.api.module.player.model.Guest;
import com.example.fantasygame.api.module.player.model.PasswordHasher;
import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.PlayerRepository;
import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;
import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;
import com.example.fantasygame.api.shared.contracts.player.PlayerCreatedEvent;

import java.util.Objects;

public class PlayerService implements CreatePlayerAccountUseCase {

    private final PasswordHasher hasher;
    private final PlayerRepository repository;
    private final IntegrationEventBus eventBus;

    public PlayerService(PasswordHasher passwordHasher, PlayerRepository repository, IntegrationEventBus eventBus) {
        this.hasher = passwordHasher;
        this.repository = repository;
        this.eventBus = eventBus;
    }

    @Override
    public PlayerId create(CreatePlayerAccountCommand cmd) {
        Objects.requireNonNull(cmd, "cmd must not be null");

        Guest guest = Guest.of(cmd.username(), cmd.email(), cmd.plainPassword());

        // Fixed order: when both are taken, the username is reported first.
        if (repository.existsByUsername(guest.username())) {
            throw new UsernameAlreadyExistsException(cmd.username());
        }
        if (repository.existsByEmail(guest.email())) {
            throw new EmailAlreadyExistsException(cmd.email());
        }

        Player saved = repository.save(guest.toPlayer(hasher));
        eventBus.publish(PlayerCreatedEvent.of(saved.id().value()));
        return saved.id();
    }

}
