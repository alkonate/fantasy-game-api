package com.example.fantasygame.api.module.hero.infrastructure.web;

import com.example.fantasygame.api.module.hero.application.CreateHeroProfileCommand;
import com.example.fantasygame.api.module.hero.application.CreateHeroProfileUseCase;
import com.example.fantasygame.api.module.hero.application.ListHeroProfilesCommand;
import com.example.fantasygame.api.module.hero.application.ListHeroProfilesUseCase;
import com.example.fantasygame.api.shared.web.AuthenticatedPlayer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/heroes")
public class HeroController {
    private final CreateHeroProfileUseCase createHeroProfile;
    private final ListHeroProfilesUseCase listHeroProfiles;

    public HeroController(CreateHeroProfileUseCase createHeroProfile, ListHeroProfilesUseCase listHeroProfiles) {
        this.createHeroProfile = createHeroProfile;
        this.listHeroProfiles = listHeroProfiles;
    }

    /** Create a hero profile for the authenticated player; returns its sheet. */
    @PostMapping
    public ResponseEntity<HeroSheetResponse> create(AuthenticatedPlayer player, @RequestBody CreateHeroRequest request) {
        var sheet = createHeroProfile.create(new CreateHeroProfileCommand(
                player.id(), request.name(), request.species(), request.heroClass(), request.abilitiesByCode()));
        return ResponseEntity.created(URI.create("/heroes/" + sheet.id())).body(HeroSheetResponse.of(sheet));
    }

    /** The authenticated player's heroes, oldest first. */
    @GetMapping
    public List<HeroListItemResponse> list(AuthenticatedPlayer player) {
        return listHeroProfiles.list(new ListHeroProfilesCommand(player.id(), player.id())).stream()
                .map(HeroListItemResponse::of)
                .toList();
    }
}
