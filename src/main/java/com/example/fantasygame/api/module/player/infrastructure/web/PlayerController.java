package com.example.fantasygame.api.module.player.infrastructure.web;

import com.example.fantasygame.api.module.player.application.CreatePlayerAccountCommand;
import com.example.fantasygame.api.module.player.application.CreatePlayerAccountUseCase;
import com.example.fantasygame.api.module.player.application.PlayerProfileView;
import com.example.fantasygame.api.module.player.application.ViewPlayerProfileCommand;
import com.example.fantasygame.api.module.player.application.ViewPlayerProfileUseCase;
import com.example.fantasygame.api.shared.web.AuthenticatedPlayer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/players")
public class PlayerController {
    private final CreatePlayerAccountUseCase createPlayerAccount;
    private final ViewPlayerProfileUseCase viewPlayerProfile;

    public PlayerController(CreatePlayerAccountUseCase createPlayerAccount, ViewPlayerProfileUseCase viewPlayerProfile) {
        this.createPlayerAccount = createPlayerAccount;
        this.viewPlayerProfile = viewPlayerProfile;
    }

    /** J1: create an account. */
    @PostMapping
    public ResponseEntity<PlayerCreatedResponse> create(@RequestBody CreatePlayerRequest request) {
        var playerId = createPlayerAccount.create(
                new CreatePlayerAccountCommand(request.username(), request.email(), request.password())).value();
        return ResponseEntity.created(URI.create("/players/" + playerId)).body(new PlayerCreatedResponse(playerId));
    }

    /** J3: view one's own profile. */
    @GetMapping("/{playerId}")
    public PlayerProfileView view(AuthenticatedPlayer player, @PathVariable("playerId") UUID playerId) {
        return viewPlayerProfile.view(new ViewPlayerProfileCommand(player.id(), playerId));
    }
}
