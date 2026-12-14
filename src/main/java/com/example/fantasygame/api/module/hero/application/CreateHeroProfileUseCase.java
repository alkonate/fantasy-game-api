package com.example.fantasygame.api.module.hero.application;

public interface CreateHeroProfileUseCase {
    /** Creates the profile and returns its whole sheet. */
    HeroProfileSheet create(CreateHeroProfileCommand cmd);
}
