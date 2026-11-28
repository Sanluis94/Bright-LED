package com.example.projeto_integrador_java;

import com.example.projeto_integrador_java.gamepanel.JoystickVector;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class JoystickVectorTest {
    @Test
    public void offsetInsideRadiusScalesProportionally() {
        JoystickVector input = JoystickVector.fromOffset(3, -4, 10);
        assertEquals(0.3, input.x, 1e-9);
        assertEquals(-0.4, input.y, 1e-9);
    }

    @Test
    public void offsetOutsideRadiusPreservesDirectionAtFullMagnitude() {
        JoystickVector input = JoystickVector.fromOffset(-30, 40, 10);
        assertEquals(-0.6, input.x, 1e-9);
        assertEquals(0.8, input.y, 1e-9);
        assertEquals(1, Math.hypot(input.x, input.y), 1e-9);
    }

    @Test
    public void invalidOrCenteredInputIsNeutral() {
        assertSame(JoystickVector.ZERO, JoystickVector.fromOffset(0, 0, 10));
        assertSame(JoystickVector.ZERO, JoystickVector.fromOffset(2, 3, 0));
        assertSame(JoystickVector.ZERO, JoystickVector.fromOffset(Double.NaN, 3, 10));
        assertSame(JoystickVector.ZERO, JoystickVector.fromOffset(2, 3, Double.POSITIVE_INFINITY));
    }
}
