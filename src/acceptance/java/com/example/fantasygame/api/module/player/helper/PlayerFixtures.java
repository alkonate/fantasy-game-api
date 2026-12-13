package com.example.fantasygame.api.module.player.helper;

import com.example.fantasygame.api.module.player.application.CreatePlayerAccountCommand;
import com.example.fantasygame.api.module.player.model.Player;
import com.example.fantasygame.api.module.player.model.valueobject.Email;
import com.example.fantasygame.api.module.player.model.valueobject.HashedPassword;
import com.example.fantasygame.api.module.player.model.valueobject.Username;

import java.util.Objects;

public final class PlayerFixtures {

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

    public static Player aPlayerWithEmail(String email) {
        return Player.register(
                Username.of("aria"),
                Email.of(Objects.requireNonNull(email)),
                HashedPassword.of("hashed_secret123!")
        );
    }
}
