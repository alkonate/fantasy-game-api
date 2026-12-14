package com.example.fantasygame.api.shared.web;

/** No valid bearer token on a route that requires one. */
public class NotAuthenticatedException extends RuntimeException {
    public NotAuthenticatedException() {
        super("Not authenticated");
    }
}
