package com.example.fantasygame.api.module.player.helper;

import com.example.fantasygame.api.module.player.application.CreatePlayerAccountCommand;
import com.example.fantasygame.api.module.player.application.LoginPlayerCommand;
import com.example.fantasygame.api.module.player.application.ViewPlayerProfileCommand;
import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.PlayerId;
import com.example.fantasygame.api.module.player.model.valueobject.Username;

import java.util.Objects;

public final class PlayerFixtures {

    public static final String DEFAULT_PLAIN_PASSWORD = "secret123!";

    public static CreatePlayerAccountCommand createPlayerAccountCmd(String username, String email, String plainPassword) {
        var usr = Objects.requireNonNullElse(username,"Aria");
        var eml = Objects.requireNonNullElse(email,"aria@exemple.com");
        var pass = Objects.requireNonNullElse(plainPassword,"secret123!");
        return new CreatePlayerAccountCommand(usr, eml, pass);
    }

    public static CreatePlayerAccountCommand createPlayerAccountCmd(String username) {
        var usr = Objects.requireNonNull(username);
        var eml = "aria@exemple.com";
        var pass = "secret123!";
        return createPlayerAccountCmd(usr, eml, pass);
    }

    public static CreatePlayerAccountCommand createPlayerAccountCmdWithEmail(String email) {
        var usr = "aria";
        var eml = Objects.requireNonNull(email);
        var pass = "secret123!";
        return createPlayerAccountCmd(usr, eml, pass);
    }

    public static Player aPlayer(String username) {
        return Player.register(
                Username.of(Objects.requireNonNull(username)),
                Email.of(username.toLowerCase() + "@example.com"),
                HashedPassword.of("hashed_secret123!")
        );
    }

    /**
     * The username is derived from the local part of the email ("bob@example.com" -> "bob"),
     * so that it does not collide with a player created by {@link #aPlayer(String)}.
     */
    public static Player aPlayerWithEmail(String email) {
        String localPart = Objects.requireNonNull(email).substring(0, email.indexOf('@'));
        return Player.register(
                Username.of(localPart.replaceAll("[^A-Za-z0-9_]", "_")),
                Email.of(email),
                HashedPassword.of("hashed_secret123!")
        );
    }

    public static Player aPlayer(String username, String email, HashedPassword hashedPassword) {
        return Player.register(Username.of(username), Email.of(email), hashedPassword);
    }

    public static ViewPlayerProfileCommand viewPlayerProfileCmd(PlayerId requesterId, PlayerId playerId) {
        return new ViewPlayerProfileCommand(requesterId.value(), playerId.value());
    }

    public static LoginPlayerCommand loginPlayerCmd(String email, String plainPassword) {
        return new LoginPlayerCommand(email, plainPassword);
    }
}
