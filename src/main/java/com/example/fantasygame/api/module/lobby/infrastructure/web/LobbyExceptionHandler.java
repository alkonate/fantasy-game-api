package com.example.fantasygame.api.module.lobby.infrastructure.web;

import com.example.fantasygame.api.module.lobby.model.exception.HeroNotFoundException;
import com.example.fantasygame.api.module.lobby.model.exception.LobbyFullException;
import com.example.fantasygame.api.module.lobby.model.exception.LobbyNotFoundException;
import com.example.fantasygame.api.module.lobby.model.exception.LobbyNotOpenException;
import com.example.fantasygame.api.module.lobby.model.exception.NotLobbyHostException;
import com.example.fantasygame.api.module.lobby.model.exception.PlayerInLobbyOrMatchException;
import com.example.fantasygame.api.module.lobby.model.exception.PlayerNotInLobbyException;
import com.example.fantasygame.api.shared.web.ApiError;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static com.example.fantasygame.api.shared.web.GlobalExceptionHandler.error;
import static org.springframework.http.HttpStatus.*;

/** Maps the lobby context's exceptions to HTTP errors. */
@RestControllerAdvice
@Order(1)
public class LobbyExceptionHandler {

    @ExceptionHandler(LobbyNotFoundException.class)
    public ResponseEntity<ApiError> lobbyNotFound() {
        return error(NOT_FOUND, "LOBBY_NOT_FOUND", "Le lobby est introuvable.");
    }

    @ExceptionHandler(HeroNotFoundException.class)
    public ResponseEntity<ApiError> heroNotFound() {
        return error(NOT_FOUND, "HERO_NOT_FOUND", "Ce héros est introuvable parmi les héros du joueur.");
    }

    @ExceptionHandler(LobbyFullException.class)
    public ResponseEntity<ApiError> lobbyFull() {
        return error(CONFLICT, "LOBBY_FULL", "Le lobby est plein.");
    }

    @ExceptionHandler(LobbyNotOpenException.class)
    public ResponseEntity<ApiError> lobbyNotOpen() {
        return error(CONFLICT, "LOBBY_NOT_OPEN", "Le lobby n'est plus ouvert.");
    }

    @ExceptionHandler(PlayerInLobbyOrMatchException.class)
    public ResponseEntity<ApiError> playerAlreadyInLobbyOrGame() {
        return error(CONFLICT, "PLAYER_ALREADY_IN_LOBBY_OR_GAME", "Le joueur est déjà dans un lobby ou une partie.");
    }

    @ExceptionHandler(PlayerNotInLobbyException.class)
    public ResponseEntity<ApiError> playerNotInLobby() {
        return error(FORBIDDEN, "PLAYER_NOT_IN_LOBBY", "Le joueur n'est pas membre de ce lobby.");
    }

    @ExceptionHandler(NotLobbyHostException.class)
    public ResponseEntity<ApiError> notLobbyHost() {
        return error(FORBIDDEN, "NOT_LOBBY_HOST", "Seul l'hôte du lobby peut effectuer cette action.");
    }
}
