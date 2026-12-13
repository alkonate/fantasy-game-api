package com.example.fantasygame.api.module.player.model;

import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;
import com.example.fantasygame.api.module.player.model.valueobject.Username;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.Objects;

@Accessors(fluent = true)
@Getter
public final class Player {

    private final PlayerId id;
    private final Username username;
    private final Email email;
    private final HashedPassword password;

    private Player(PlayerId id, Username username, Email email, HashedPassword password) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.username = Objects.requireNonNull(username, "username must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
        this.password = Objects.requireNonNull(password, "password must not be null");
    }

    public static Player register(
            Username username,
            Email email,
            HashedPassword password
    ) {
        return new Player(PlayerId.generate(), username, email, password);
    }

    /**
     * Rebuilds a stored player without applying creation rules (used by repositories and test givens).
     */
    public static Player restore(
            PlayerId id,
            Username username,
            Email email,
            HashedPassword password
    ) {
        return new Player(id, username, email, password);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Player other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}

