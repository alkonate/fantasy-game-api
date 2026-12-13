package com.example.fantasygame.api.module.hero.infrastructure;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Fixed clock with a no-arg constructor, so PicoContainer can inject it into the service. */
public class TestFixedClock extends Clock {

    public static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return Clock.fixed(NOW, zone);
    }

    @Override
    public Instant instant() {
        return NOW;
    }
}
