package com.example.fantasygame.api.module.player.infrastructure.web;

import com.example.fantasygame.api.module.player.application.LoginPlayerCommand;
import com.example.fantasygame.api.module.player.application.LoginPlayerUseCase;
import com.example.fantasygame.api.shared.web.SessionRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sessions")
public class SessionController {
    private final LoginPlayerUseCase loginPlayer;
    private final SessionRegistry sessions;

    public SessionController(LoginPlayerUseCase loginPlayer, SessionRegistry sessions) {
        this.loginPlayer = loginPlayer;
        this.sessions = sessions;
    }

    /** J2: log in with email and password; returns the bearer token of the new session. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse login(@RequestBody CreateSessionRequest request) {
        var playerId = loginPlayer.login(new LoginPlayerCommand(request.email(), request.password())).value();
        return new SessionResponse(sessions.open(playerId), playerId);
    }
}
