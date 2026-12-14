package com.example.fantasygame.api.module.hero.application;

import com.example.fantasygame.api.module.hero.model.exception.HeroListAccessDeniedException;
import com.example.fantasygame.api.module.hero.model.exception.HeroNameExistsException;
import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.module.hero.model.HeroRepository;
import com.example.fantasygame.api.module.hero.model.valueobject.*;
import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;
import com.example.fantasygame.api.shared.contracts.hero.HeroProfileCreatedEvent;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;


public class HeroProfileService implements CreateHeroProfileUseCase, ListHeroProfilesUseCase {
    private final HeroRepository repository;
    private final IntegrationEventBus bus;
    private final Clock clock;

    public HeroProfileService(HeroRepository heroRepo, IntegrationEventBus publisher, Clock clock) {
        this.repository = heroRepo;
        this.bus = publisher;
        this.clock = clock;
    }

    @Override
    public HeroProfileSheet create(CreateHeroProfileCommand cmd) {
        var playerId = new PlayerId(cmd.playerId());
        var name = Name.fromInput(cmd.name());
        if (repository.findByName(name).isPresent()) {
            throw new HeroNameExistsException(name.value());
        }

        var profile = HeroProfile.create(
                playerId,
                name,
                HeroSpecies.from(cmd.species()),
                HeroClass.from(cmd.heroClass()),
                Abilities.chosenFromNames(cmd.abilities()),
                clock.instant()
        );

        var saved = repository.save(profile);

        bus.publish(HeroProfileCreatedEvent.of(saved.id().value(), playerId.value(), saved.name().value()));

        return HeroProfileSheet.of(saved);
    }

    @Override
    public List<HeroProfileSummary> list(ListHeroProfilesCommand cmd) {
        var requesterId = new PlayerId(cmd.requesterId());
        var playerId = new PlayerId(cmd.playerId());
        if (!requesterId.equals(playerId)) {
            throw new HeroListAccessDeniedException();
        }

        return repository.findByPlayerId(playerId).stream()
                .sorted(Comparator.comparing(HeroProfile::createdAt))
                .map(HeroProfileSummary::of)
                .toList();
    }
}
