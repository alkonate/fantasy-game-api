package com.example.fantasygame.api.module.hero.application;

import java.util.List;

public interface ListHeroProfilesUseCase {
    /** The player's hero profiles, oldest first. */
    List<HeroProfileSummary> list(ListHeroProfilesCommand cmd);
}
