package com.example.fantasygame.api.module.player.infrastructure.web;

import com.example.fantasygame.api.module.player.model.exception.EmailAlreadyExistsException;
import com.example.fantasygame.api.module.player.model.exception.InvalidCredentialsException;
import com.example.fantasygame.api.module.player.model.exception.InvalidEmailException;
import com.example.fantasygame.api.module.player.model.exception.InvalidPasswordException;
import com.example.fantasygame.api.module.player.model.exception.InvalidUsernameException;
import com.example.fantasygame.api.module.player.model.exception.ProfileAccessDeniedException;
import com.example.fantasygame.api.module.player.model.exception.UsernameAlreadyExistsException;
import com.example.fantasygame.api.shared.web.ApiError;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static com.example.fantasygame.api.shared.web.GlobalExceptionHandler.error;
import static org.springframework.http.HttpStatus.*;

/** Maps the player context's exceptions to HTTP errors. */
@RestControllerAdvice
@Order(1)
public class PlayerExceptionHandler {

    @ExceptionHandler(InvalidUsernameException.class)
    public ResponseEntity<ApiError> invalidUsername() {
        return error(BAD_REQUEST, "INVALID_USERNAME",
                "Le pseudonyme doit contenir de 3 à 30 caractères : lettres, chiffres ou _.");
    }

    @ExceptionHandler(InvalidEmailException.class)
    public ResponseEntity<ApiError> invalidEmail() {
        return error(BAD_REQUEST, "INVALID_EMAIL", "Le courriel n'a pas un format valide.");
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ApiError> invalidPassword() {
        return error(BAD_REQUEST, "INVALID_PASSWORD", "Le mot de passe doit contenir au moins 8 caractères.");
    }

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<ApiError> usernameAlreadyUsed() {
        return error(CONFLICT, "USERNAME_ALREADY_USED", "Ce pseudonyme est déjà utilisé.");
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiError> emailAlreadyUsed() {
        return error(CONFLICT, "EMAIL_ALREADY_USED", "Ce courriel est déjà utilisé.");
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiError> invalidCredentials() {
        return error(UNAUTHORIZED, "INVALID_CREDENTIALS", "Courriel ou mot de passe invalide.");
    }

    @ExceptionHandler(ProfileAccessDeniedException.class)
    public ResponseEntity<ApiError> profileAccessDenied() {
        return error(FORBIDDEN, "PROFILE_ACCESS_DENIED", "Un joueur ne peut consulter que son propre profil.");
    }
}
