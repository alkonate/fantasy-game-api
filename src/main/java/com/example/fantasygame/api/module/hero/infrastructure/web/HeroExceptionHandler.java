package com.example.fantasygame.api.module.hero.infrastructure.web;

import com.example.fantasygame.api.module.hero.model.exception.HeroNameExistsException;
import com.example.fantasygame.api.module.hero.model.exception.InvalidAbilityException;
import com.example.fantasygame.api.module.hero.model.exception.InvalidAbilityScoreException;
import com.example.fantasygame.api.module.hero.model.exception.InvalidHeroClassException;
import com.example.fantasygame.api.module.hero.model.exception.InvalidHeroNameException;
import com.example.fantasygame.api.module.hero.model.exception.InvalidHeroSpeciesException;
import com.example.fantasygame.api.shared.web.ApiError;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static com.example.fantasygame.api.shared.web.GlobalExceptionHandler.error;
import static org.springframework.http.HttpStatus.*;

/** Maps the hero context's exceptions to HTTP errors. */
@RestControllerAdvice
@Order(1)
public class HeroExceptionHandler {

    /** Unknown species or class, missing, extra or unknown ability: the request itself is malformed. */
    @ExceptionHandler({InvalidHeroSpeciesException.class, InvalidHeroClassException.class, InvalidAbilityException.class})
    public ResponseEntity<ApiError> invalidRequest() {
        return error(BAD_REQUEST, "INVALID_REQUEST",
                "La requête est mal formée : espèce, classe ou caractéristiques invalides.");
    }

    @ExceptionHandler(HeroNameExistsException.class)
    public ResponseEntity<ApiError> heroNameTaken() {
        return error(CONFLICT, "HERO_NAME_TAKEN", "Ce nom de héros est déjà utilisé.");
    }

    @ExceptionHandler(InvalidHeroNameException.class)
    public ResponseEntity<ApiError> invalidHeroName() {
        return error(UNPROCESSABLE_ENTITY, "INVALID_HERO_NAME",
                "Le nom du héros doit contenir de 2 à 30 caractères permis.");
    }

    @ExceptionHandler(InvalidAbilityScoreException.class)
    public ResponseEntity<ApiError> invalidAbilityScore() {
        return error(UNPROCESSABLE_ENTITY, "INVALID_ABILITY_SCORE", "Chaque caractéristique doit valoir de 3 à 18.");
    }
}
