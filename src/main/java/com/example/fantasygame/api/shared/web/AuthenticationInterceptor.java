package com.example.fantasygame.api.shared.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Objects;
import java.util.Set;

/** Every route requires {@code Authorization: Bearer <token>}, except account creation and login. */
public class AuthenticationInterceptor implements HandlerInterceptor {
    static final String ATTRIBUTE = AuthenticatedPlayer.class.getName();
    private static final String BEARER_PREFIX = "Bearer ";
    private static final Set<String> PUBLIC_ROUTES = Set.of("POST /players", "POST /sessions");

    private final SessionRegistry sessions;

    public AuthenticationInterceptor(SessionRegistry sessions) {
        this.sessions = Objects.requireNonNull(sessions, "sessions must not be null");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (PUBLIC_ROUTES.contains(request.getMethod() + " " + request.getRequestURI())) {
            return true;
        }
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            throw new NotAuthenticatedException();
        }
        var playerId = sessions.playerOf(header.substring(BEARER_PREFIX.length()).strip())
                .orElseThrow(NotAuthenticatedException::new);
        request.setAttribute(ATTRIBUTE, new AuthenticatedPlayer(playerId));
        return true;
    }
}
