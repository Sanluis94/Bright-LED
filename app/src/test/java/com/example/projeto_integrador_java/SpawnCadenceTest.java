package com.example.projeto_integrador_java;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SpawnCadenceTest {
    @Test
    public void spawnsOnTheExactIntervalAndRepeats() {
        SpawnCadence cadence = new SpawnCadence(3);
        for (int round = 0; round < 3; round++) {
            assertFalse(cadence.advance());
            assertFalse(cadence.advance());
            assertTrue(cadence.advance());
        }
    }

    @Test
    public void eachRoundStartsWithAFullCountdown() {
        SpawnCadence previous = new SpawnCadence(2);
        assertFalse(previous.advance());
        SpawnCadence next = new SpawnCadence(2);
        assertFalse(next.advance());
        assertTrue(next.advance());
        assertTrue(previous.advance());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNonPositiveIntervals() {
        new SpawnCadence(0);
    }
}
