package com.example.fantasygame.api.module.player.model.valueobject;

import java.util.Locale;

public record Email(String value) {
    public static Email of(String email) {
        return new Email(email);
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Email(String value1)
                && value.toLowerCase(Locale.ROOT).equals(value1.toLowerCase(Locale.ROOT));
    }

    @Override
    public int hashCode() {
        return value.toLowerCase(Locale.ROOT).hashCode();
    }
}
