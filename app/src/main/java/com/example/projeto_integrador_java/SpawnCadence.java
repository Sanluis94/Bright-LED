package com.example.projeto_integrador_java;

/** Owns the spawn countdown for one round, measured in simulation updates. */
public final class SpawnCadence {
    private final int interval;
    private int remaining;

    public SpawnCadence(int interval) {
        if (interval < 1) {
            throw new IllegalArgumentException("Spawn interval must be positive");
        }
        this.interval = interval;
        remaining = interval;
    }

    public boolean advance() {
        if (--remaining > 0) {
            return false;
        }
        remaining = interval;
        return true;
    }
}
