package com.example.fantasygame.api.module.player.application;

import com.example.fantasygame.api.module.player.model.exception.EmailAlreadyExistsException;
import com.example.fantasygame.api.module.player.model.exception.InvalidCredentialsException;
import com.example.fantasygame.api.module.player.model.exception.PlayerValidationException;
import com.example.fantasygame.api.module.player.model.exception.ProfileAccessDeniedException;
import com.example.fantasygame.api.module.player.model.exception.UsernameAlreadyExistsException;
import com.example.fantasygame.api.module.player.model.Guest;
import com.example.fantasygame.api.module.player.model.PasswordHasher;
import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.PlayerRepository;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.PlainPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;
import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;
import com.example.fantasygame.api.shared.contracts.player.PlayerCreatedEvent;

import java.util.Objects;
import java.util.Optional;

public class PlayerService implements CreatePlayerAccountUseCase, LoginPlayerUseCase, ViewPlayerProfileUseCase {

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

    @Override
    public PlayerId login(LoginPlayerCommand cmd) {
        Objects.requireNonNull(cmd, "cmd must not be null");
        Objects.requireNonNull(cmd.email(), "email must not be null");
        Objects.requireNonNull(cmd.plainPassword(), "plainPassword must not be null");

        // Unknown account, malformed email or malformed password: same generic error.
        Player player = findByEmail(cmd.email()).orElseThrow(InvalidCredentialsException::new);
        player.authenticate(toPlainPassword(cmd.plainPassword()), hasher);
        return player.id();
    }

    @Override
    public PlayerProfileView view(ViewPlayerProfileCommand cmd) {
        Objects.requireNonNull(cmd, "cmd must not be null");
        PlayerId requesterId = new PlayerId(cmd.requesterId());
        PlayerId playerId = new PlayerId(cmd.playerId());

        // Checked before loading: a refusal never reveals whether the other player exists.
        if (!requesterId.equals(playerId)) {
            throw new ProfileAccessDeniedException();
        }

        // The requester identity is trusted (authenticated), so the player is expected to exist.
        Player player = repository.findById(playerId)
                .orElseThrow(() -> new IllegalStateException("Authenticated player not found: " + playerId.value()));
        return PlayerProfileView.of(player);
    }

    private Optional<Player> findByEmail(String email) {
        try {
            return repository.findByEmail(Email.of(email));
        } catch (PlayerValidationException e) {
            return Optional.empty();
        }
    }

    private static PlainPassword toPlainPassword(String plainPassword) {
        try {
            return PlainPassword.of(plainPassword);
        } catch (PlayerValidationException e) {
            throw new InvalidCredentialsException();
        }
    }
}
