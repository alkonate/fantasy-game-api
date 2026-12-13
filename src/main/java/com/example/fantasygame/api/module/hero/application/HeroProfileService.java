package com.example.fantasygame.api.module.hero.application;

import com.example.fantasygame.api.module.hero.model.exception.HeroNameExistsException;
import com.example.fantasygame.api.module.hero.model.HeroProfile;
import com.example.fantasygame.api.module.hero.model.HeroRepository;
import com.example.fantasygame.api.module.hero.model.valueobject.*;
import com.example.fantasygame.api.shared.contracts.IntegrationEventBus;
import com.example.fantasygame.api.shared.contracts.hero.HeroProfileCreatedEvent;


public class HeroProfileService implements CreateHeroProfileUseCase {
    private final HeroRepository repository;
    private final IntegrationEventBus bus;

    public HeroProfileService(HeroRepository heroRepo, IntegrationEventBus publisher) {
        this.repository = heroRepo;
        this.bus = publisher;
    }

    @Override
    public HeroProfileId create(CreateHeroProfileCommand cmd) {
        var playerId = new PlayerId(cmd.playerId());
        var name = new Name(cmd.name() == null ? null : cmd.name().strip());
        if (repository.findByName(name).isPresent()) {
            throw new HeroNameExistsException(name.value());
        }

        var profile = HeroProfile.create(
                playerId,
                name,
                HeroSpecies.from(cmd.species()),
                HeroClass.from(cmd.heroClass()),
                Abilities.chosenFromNames(cmd.abilities())
        );

        var profileId = repository.save(profile).id();

        bus.publish(HeroProfileCreatedEvent.of(profileId.value(),playerId.value(),profile.name().value()));

        return profileId;
    }
}
