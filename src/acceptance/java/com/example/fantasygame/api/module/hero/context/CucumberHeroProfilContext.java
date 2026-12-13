package com.example.fantasygame.api.module.hero.context;

import com.example.fantasygame.api.module.hero.application.CreateHeroProfileCommand;
import com.example.fantasygame.api.module.hero.application.HeroProfileSummary;
import com.example.fantasygame.api.module.hero.application.HeroProfileService;
import com.example.fantasygame.api.module.hero.infrastructure.TestFixedClock;
import com.example.fantasygame.api.module.hero.infrastructure.TestInMemoryEventBus;
import com.example.fantasygame.api.module.hero.infrastructure.TestInMemoryHeroRepository;
import com.example.fantasygame.api.module.hero.model.valueobject.HeroProfileId;
import com.example.fantasygame.api.module.hero.model.valueobject.PlayerId;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Optional;

@Getter
public class CucumberHeroProfilContext {

    private PlayerId playerId = PlayerId.generate();
    private final HeroProfileService service;
    private final TestInMemoryHeroRepository repository;
    private final TestInMemoryEventBus bus;

    @Setter
    private HeroProfileId targetHeroProfileId;
    @Setter
    private CreateHeroProfileCommand lastCommand;
    @Setter
    private List<HeroProfileSummary> heroProfileList;
    private RuntimeException caughtException;
    private int heroCountBeforeExecute;

    // The clock is requested here so that PicoContainer registers it and injects it into the service
    public CucumberHeroProfilContext(HeroProfileService service, TestInMemoryHeroRepository repository,
                                     TestInMemoryEventBus bus, TestFixedClock clock) {
        this.service = service;
        this.repository = repository;
        this.bus = bus;
    }

    public void prepare(Runnable action) {
        action.run();
    }

    public void execute(Runnable action) {
        this.caughtException = null;
        this.heroCountBeforeExecute = repository.count();
        try {
            action.run();
        } catch (RuntimeException ex) {
            this.caughtException = ex;
        }
    }

    public Optional<RuntimeException> getCaughtException() {
        return Optional.ofNullable(caughtException);
    }

    public void reset() {
        this.playerId = PlayerId.generate();
        this.targetHeroProfileId = null;
        this.lastCommand = null;
        this.heroProfileList = null;
        this.caughtException = null;
        this.heroCountBeforeExecute = 0;
    }
}