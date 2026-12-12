package com.example.fantasygame.api.module.player.model.valueobject;

import lombok.Setter;

import java.util.Locale;
import java.util.Objects;

public record Username(String value) {


    public Username {
        value = Objects.requireNonNull(value);
    }

    public static Username of(String username) {
        return new Username(username);
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Username(String value1)
                && value.toLowerCase(Locale.ROOT).equals(value1.toLowerCase(Locale.ROOT));
    }

    @Override
    public int hashCode() {
        return value.toLowerCase(Locale.ROOT).hashCode();
    }

}
