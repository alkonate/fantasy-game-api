package com.example.fantasygame.api.shared.web;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Errors that are not specific to a context: authentication, malformed requests, unknown routes and
 * unexpected failures. Ordered last so that each context's handler maps its own exceptions first.
 */
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(NotAuthenticatedException.class)
    public ResponseEntity<ApiError> notAuthenticated() {
        return error(HttpStatus.UNAUTHORIZED, "NOT_AUTHENTICATED", "Un jeton d'authentification valide est requis.");
    }

    @ExceptionHandler(ForbiddenActionException.class)
    public ResponseEntity<ApiError> forbidden() {
        return error(HttpStatus.FORBIDDEN, "FORBIDDEN_ACTION", "Cette action est interdite à ce joueur.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception ex) {
        logger.error("Unexpected error", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Une erreur inattendue est survenue.");
    }

    /** Framework errors (malformed body, bad path variable, unknown route...) get the common error shape. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        ApiError apiError = switch (statusCode.value()) {
            case 400 -> new ApiError("INVALID_REQUEST", "La requête est mal formée : champ absent ou format invalide.");
            case 404 -> new ApiError("NOT_FOUND", "La ressource demandée est introuvable.");
            case 405 -> new ApiError("METHOD_NOT_ALLOWED", "Cette méthode n'est pas permise sur cette ressource.");
            case 415 -> new ApiError("UNSUPPORTED_MEDIA_TYPE", "Le corps de la requête doit être en JSON.");
            default -> new ApiError("REQUEST_ERROR", "La requête n'a pas pu être traitée.");
        };
        return new ResponseEntity<>(apiError, headers, statusCode);
    }

    public static ResponseEntity<ApiError> error(HttpStatus status, String code, String description) {
        return ResponseEntity.status(status).body(new ApiError(code, description));
    }
}
