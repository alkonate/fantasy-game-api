package com.example.fantasygame.api.shared.web;

import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/** Injects the {@link AuthenticatedPlayer} set by the {@link AuthenticationInterceptor}. */
public class AuthenticatedPlayerArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return AuthenticatedPlayer.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        Object player = webRequest.getAttribute(AuthenticationInterceptor.ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
        if (player == null) {
            throw new NotAuthenticatedException();
        }
        return player;
    }
}
